package com.janne6565.wichtler.services.auth.oauth;

import com.janne6565.wichtler.configuration.WichtlerProperties;
import com.janne6565.wichtler.entity.AdminUserEntity;
import com.janne6565.wichtler.model.exception.BadGatewayException;
import com.janne6565.wichtler.model.exception.OAuthAccessDeniedException;
import com.janne6565.wichtler.model.exception.UnauthorizedException;
import com.janne6565.wichtler.services.auth.AdminAccountService;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Hand-rolled OIDC authorization-code flow against Authentik for organisers. Only members of the
 * configured admin group get in. Not transactional itself: it wraps two remote calls and must not
 * hold a database connection across them.
 */
@Slf4j
@Service
public class AuthentikOAuthService {

    private static final ParameterizedTypeReference<Map<String, Object>> JSON_MAP = new ParameterizedTypeReference<>() {};
    private static final int STATE_BYTES = 32;

    private final WichtlerProperties.OAuth config;
    private final RestClient restClient;
    private final AdminAccountService adminAccountService;
    private final SecureRandom random = new SecureRandom();

    public AuthentikOAuthService(WichtlerProperties properties, RestClient oAuthRestClient, AdminAccountService adminAccountService) {
        this.config = properties.oauth();
        this.restClient = oAuthRestClient;
        this.adminAccountService = adminAccountService;
    }

    public String newState() {
        byte[] bytes = new byte[STATE_BYTES];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String authorizationUrl(String state) {
        if (config.clientId() == null || config.clientId().isBlank()) {
            throw new BadGatewayException("SSO is not configured");
        }
        return config.authorizationUri()
                + "?client_id=" + encode(config.clientId())
                + "&redirect_uri=" + encode(config.callbackUri())
                + "&response_type=code"
                + "&scope=" + encode(config.scope())
                + "&state=" + encode(state);
    }

    /** Validates the state against the cookie, exchanges the code and resolves the organiser. */
    public AdminUserEntity handleCallback(String code, String state, String cookieState) {
        if (state == null || cookieState == null
                || !MessageDigest.isEqual(state.getBytes(StandardCharsets.UTF_8), cookieState.getBytes(StandardCharsets.UTF_8))) {
            throw new UnauthorizedException("OAuth state does not match this browser");
        }
        if (code == null || code.isBlank()) {
            throw new UnauthorizedException("Missing authorization code");
        }
        Map<String, Object> userInfo = fetchUserInfo(exchangeCode(code));
        String subject = string(userInfo.get("sub"));
        if (subject == null) {
            throw new BadGatewayException("Userinfo without subject");
        }
        if (!groups(userInfo).contains(config.adminGroup())) {
            throw new OAuthAccessDeniedException("Identity is not in " + config.adminGroup());
        }
        String name = firstNonBlank(string(userInfo.get("given_name")), string(userInfo.get("name")),
                string(userInfo.get("preferred_username")));
        return adminAccountService.resolve("authentik:" + subject, name);
    }

    private String exchangeCode(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("code", code);
        form.add("redirect_uri", config.callbackUri());
        form.add("client_id", config.clientId());
        form.add("client_secret", config.clientSecret());
        try {
            Map<String, Object> response = restClient.post()
                    .uri(config.tokenUri())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(form)
                    .retrieve()
                    .body(JSON_MAP);
            if (response == null || response.get("access_token") == null) {
                throw new BadGatewayException("Token exchange returned no access token");
            }
            return String.valueOf(response.get("access_token"));
        } catch (RestClientException ex) {
            log.error("Token exchange with Authentik failed", ex);
            throw new BadGatewayException("Token exchange failed");
        }
    }

    private Map<String, Object> fetchUserInfo(String accessToken) {
        try {
            Map<String, Object> userInfo = restClient.get()
                    .uri(config.userInfoUri())
                    .header("Authorization", "Bearer " + accessToken)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(JSON_MAP);
            if (userInfo == null) {
                throw new BadGatewayException("Empty userinfo");
            }
            return userInfo;
        } catch (RestClientException ex) {
            log.error("Userinfo request to Authentik failed", ex);
            throw new BadGatewayException("Userinfo failed");
        }
    }

    private static List<String> groups(Map<String, Object> userInfo) {
        if (userInfo.get("groups") instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return List.of();
    }

    private static String string(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "Admin";
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
