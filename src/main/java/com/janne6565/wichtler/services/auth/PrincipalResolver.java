package com.janne6565.wichtler.services.auth;

import com.janne6565.wichtler.model.core.PrincipalKind;
import com.janne6565.wichtler.repository.AdminUserRepository;
import com.janne6565.wichtler.repository.MemberRepository;
import com.janne6565.wichtler.security.WichtlerPrincipal;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Turns a parsed token into a live principal, or nothing if the account or version is gone. */
@Component
@RequiredArgsConstructor
public class PrincipalResolver {

    private final AdminUserRepository adminUserRepository;
    private final MemberRepository memberRepository;

    @Transactional(readOnly = true)
    public Optional<WichtlerPrincipal> resolve(JwtService.ParsedToken token) {
        if (token.kind() == PrincipalKind.ADMIN) {
            return adminUserRepository.findById(token.subject())
                    .filter(admin -> admin.getTokenVersion() == token.tokenVersion())
                    .map(admin -> new WichtlerPrincipal(PrincipalKind.ADMIN, admin.getId(), null));
        }
        return memberRepository.findById(token.subject())
                .filter(member -> member.getTokenVersion() == token.tokenVersion())
                // The organiser's seat never signs in on its own; SSO covers it.
                .filter(member -> !member.isOrganiser())
                .map(member -> new WichtlerPrincipal(PrincipalKind.MEMBER, member.getId(), member.getSession().getId()));
    }
}
