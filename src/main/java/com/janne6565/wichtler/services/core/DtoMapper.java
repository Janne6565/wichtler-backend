package com.janne6565.wichtler.services.core;

import com.janne6565.wichtler.entity.ExclusionEntity;
import com.janne6565.wichtler.entity.MemberEntity;
import com.janne6565.wichtler.entity.WichtelSessionEntity;
import com.janne6565.wichtler.model.admin.AdminMemberDto;
import com.janne6565.wichtler.model.admin.ExclusionDto;
import com.janne6565.wichtler.model.core.MemberSelfDto;
import com.janne6565.wichtler.model.core.SessionInfoDto;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {

    public SessionInfoDto sessionInfo(WichtelSessionEntity session) {
        return new SessionInfoDto(
                session.getId(),
                session.getName(),
                session.getAdmin().getDisplayName(),
                session.getBudget(),
                session.getGiftDate(),
                session.getGiftTime(),
                session.getLocation(),
                session.getNote(),
                session.getStatus(),
                session.getRolledAt(),
                session.getRevealedAt());
    }

    public MemberSelfDto self(MemberEntity member) {
        return new MemberSelfDto(
                member.getId(),
                member.getDisplayName(),
                member.getWish(),
                member.getWishUpdatedAt(),
                member.getEnvelopeOpenedAt(),
                member.isOrganiser());
    }

    public AdminMemberDto adminMember(MemberEntity member) {
        return new AdminMemberDto(
                member.getId(),
                member.getDisplayName(),
                member.getJoinedAt(),
                member.getWish() != null,
                member.isOrganiser(),
                member.getEnvelopeOpenedAt() != null);
    }

    public ExclusionDto exclusion(ExclusionEntity exclusion) {
        return new ExclusionDto(
                exclusion.getId(),
                exclusion.getMemberA().getId(),
                exclusion.getMemberA().getDisplayName(),
                exclusion.getMemberB().getId(),
                exclusion.getMemberB().getDisplayName());
    }
}
