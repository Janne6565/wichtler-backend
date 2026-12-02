package com.janne6565.wichtler.services.core;

import com.janne6565.wichtler.configuration.WichtlerProperties;
import com.janne6565.wichtler.entity.MemberEntity;
import com.janne6565.wichtler.entity.WichtelSessionEntity;
import com.janne6565.wichtler.model.action.JoinAction;
import com.janne6565.wichtler.model.core.InvitePreviewDto;
import com.janne6565.wichtler.model.core.SessionStatus;
import com.janne6565.wichtler.model.exception.InviteClosedException;
import com.janne6565.wichtler.model.exception.InviteCodeUnknownException;
import com.janne6565.wichtler.model.exception.NameTakenException;
import com.janne6565.wichtler.model.exception.SessionFullException;
import com.janne6565.wichtler.repository.MemberRepository;
import com.janne6565.wichtler.repository.WichtelSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The public side of an invite link: the preview and joining. */
@Slf4j
@Service
@RequiredArgsConstructor
public class InviteService {

    private final WichtelSessionRepository sessionRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final DtoMapper mapper;
    private final WichtlerProperties properties;

    /** A closed (rolled) round still answers, so the page can say "already rolled, sign in". */
    @Transactional(readOnly = true)
    public InvitePreviewDto preview(String code) {
        WichtelSessionEntity session = findByCode(code);
        var names = memberRepository.findBySessionIdOrderByJoinedAtAsc(session.getId()).stream()
                .map(MemberEntity::getDisplayName)
                .toList();
        return new InvitePreviewDto(session.getInviteCode(), mapper.sessionInfo(session), names);
    }

    @Transactional
    public MemberEntity join(String code, JoinAction action) {
        WichtelSessionEntity session = sessionRepository.findAndLockById(findByCode(code).getId())
                .orElseThrow(InviteCodeUnknownException::new);
        if (session.getStatus() != SessionStatus.OPEN) {
            throw new InviteClosedException();
        }
        if (memberRepository.countBySessionId(session.getId()) >= properties.limits().maxMembersPerSession()) {
            throw new SessionFullException();
        }
        String displayName = Names.clean(action.displayName());
        String key = Names.key(displayName);
        if (memberRepository.existsBySessionIdAndNameKey(session.getId(), key)) {
            throw new NameTakenException();
        }
        MemberEntity member = new MemberEntity(session, displayName, key);
        member.setPasswordHash(passwordEncoder.encode(action.password()));
        memberRepository.save(member);
        log.debug("Member {} joined session {}", member.getId(), session.getId());
        return member;
    }

    private WichtelSessionEntity findByCode(String code) {
        return sessionRepository.findByInviteCode(WordCodeGenerator.normaliseCode(code))
                .orElseThrow(InviteCodeUnknownException::new);
    }
}
