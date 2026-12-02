package com.janne6565.wichtler.services.auth;

import com.janne6565.wichtler.entity.AdminUserEntity;
import com.janne6565.wichtler.entity.MemberEntity;
import com.janne6565.wichtler.model.action.MemberLoginAction;
import com.janne6565.wichtler.model.core.PrincipalKind;
import com.janne6565.wichtler.model.core.TokenType;
import com.janne6565.wichtler.model.exception.ForbiddenException;
import com.janne6565.wichtler.model.exception.InvalidCredentialsException;
import com.janne6565.wichtler.model.exception.MemberNotFoundException;
import com.janne6565.wichtler.model.exception.PasswordUnchangedException;
import com.janne6565.wichtler.model.exception.UnauthorizedException;
import com.janne6565.wichtler.repository.AdminUserRepository;
import com.janne6565.wichtler.repository.MemberRepository;
import com.janne6565.wichtler.repository.WichtelSessionRepository;
import com.janne6565.wichtler.security.WichtlerPrincipal;
import com.janne6565.wichtler.services.core.Names;
import com.janne6565.wichtler.services.core.WordCodeGenerator;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final WichtelSessionRepository sessionRepository;
    private final MemberRepository memberRepository;
    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * A hash to compare against when no account matched, so an unknown name costs as much time as
     * a wrong password and response times do not reveal which names exist.
     */
    private String dummyHash;

    @Transactional(readOnly = true)
    public IssuedTokens memberLogin(MemberLoginAction action) {
        Optional<MemberEntity> member = sessionRepository
                .findByInviteCode(WordCodeGenerator.normaliseCode(action.inviteCode()))
                .flatMap(session -> memberRepository.findBySessionIdAndNameKey(session.getId(), Names.key(action.displayName())))
                .filter(candidate -> candidate.getPasswordHash() != null);
        String hash = member.map(MemberEntity::getPasswordHash).orElseGet(this::dummyHash);
        boolean matches = passwordEncoder.matches(action.password(), hash);
        if (member.isEmpty() || !matches) {
            throw new InvalidCredentialsException();
        }
        return issue(member.get());
    }

    /** Exchanges a refresh cookie for a new access token. The refresh token itself is kept. */
    @Transactional(readOnly = true)
    public String refresh(String refreshToken) {
        JwtService.ParsedToken parsed = Optional.ofNullable(refreshToken)
                .flatMap(token -> jwtService.parse(token, TokenType.REFRESH))
                .orElseThrow(() -> new UnauthorizedException("No valid refresh token"));
        if (parsed.kind() == PrincipalKind.ADMIN) {
            return adminUserRepository.findById(parsed.subject())
                    .filter(admin -> admin.getTokenVersion() == parsed.tokenVersion())
                    .map(jwtService::issueAccessToken)
                    .orElseThrow(() -> new UnauthorizedException("Session expired"));
        }
        return memberRepository.findById(parsed.subject())
                .filter(member -> member.getTokenVersion() == parsed.tokenVersion())
                .filter(member -> !member.isOrganiser())
                .map(jwtService::issueAccessToken)
                .orElseThrow(() -> new UnauthorizedException("Session expired"));
    }

    /**
     * Sets a member's own password. After a reset the one-time password may not be reused.
     * Bumps the token version, so other devices still on the one-time password are signed out.
     */
    @Transactional
    public IssuedTokens changePassword(WichtlerPrincipal principal, String newPassword) {
        if (principal.isAdmin()) {
            throw new ForbiddenException("Organisers sign in through SSO and have no password here");
        }
        MemberEntity member = memberRepository.findById(principal.id()).orElseThrow(MemberNotFoundException::new);
        if (member.isMustChangePassword() && passwordEncoder.matches(newPassword, member.getPasswordHash())) {
            throw new PasswordUnchangedException();
        }
        member.setPasswordHash(passwordEncoder.encode(newPassword));
        member.setMustChangePassword(false);
        member.bumpTokenVersion();
        log.debug("Member {} set a new password", member.getId());
        return issue(member);
    }

    public IssuedTokens issue(MemberEntity member) {
        return new IssuedTokens(jwtService.issueAccessToken(member), jwtService.issueRefreshToken(member));
    }

    public IssuedTokens issue(AdminUserEntity admin) {
        return new IssuedTokens(jwtService.issueAccessToken(admin), jwtService.issueRefreshToken(admin));
    }

    private synchronized String dummyHash() {
        if (dummyHash == null) {
            dummyHash = passwordEncoder.encode("wichtler-timing-equaliser");
        }
        return dummyHash;
    }
}
