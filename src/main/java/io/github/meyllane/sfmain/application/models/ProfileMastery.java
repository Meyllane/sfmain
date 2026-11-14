package io.github.meyllane.sfmain.application.models;

import io.github.meyllane.sfmain.application.descriptors.Mastery;
import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileMasteryEntity;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileMasterySpeEntity;

import java.util.HashSet;
import java.util.Set;

public class ProfileMastery {
    private Mastery mastery;
    private int level;
    private Set<MasterySpecialization> masterySpecializations = new HashSet<>();

    public ProfileMastery(Mastery masteryElement, int level) {
        this.mastery = masteryElement;
        this.level = level;
    }

    public Mastery getMastery() {
        return mastery;
    }

    public int getLevel() {
        return level;
    }

    public Set<MasterySpecialization> getMasterySpecializations() {
        return masterySpecializations;
    }

    public void setMastery(Mastery mastery) {
        this.mastery = mastery;
    }

    public void setMasterySpecializations(Set<MasterySpecialization> masterySpecializations) {
        this.masterySpecializations = masterySpecializations;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public static ProfileMastery fromEntity(ProfileMasteryEntity entity) {
        ProfileMastery profileMastery = new ProfileMastery(
                entity.getMasteryId(),
                entity.getLevel()
        );

        for (ProfileMasterySpeEntity speEntity : entity.getProfileMasterySpeEntities()) {
            profileMastery.masterySpecializations.add(speEntity.getMasterySpecializationElement());
        }

        return profileMastery;
    }

    @Override
    public boolean equals(Object obj) {
        return obj != null && obj.getClass() == this.getClass() && ((ProfileMastery) obj).mastery.equals(mastery);
    }

    @Override
    public int hashCode() {
        return mastery.hashCode();
    }
}
