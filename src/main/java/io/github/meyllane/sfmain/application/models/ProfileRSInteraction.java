package io.github.meyllane.sfmain.application.models;

import io.github.meyllane.sfmain.persistence.database.entities.ProfileRSInteractionEntity;

import java.time.LocalDateTime;

public class ProfileRSInteraction {
    private final ResourceSpot resourceSpot;
    private int nbInteraction;
    private LocalDateTime lastInteractionDate;

    public ProfileRSInteraction(ResourceSpot resourceSpot, int nbInteraction, LocalDateTime lastInteractionDate) {
        this.resourceSpot = resourceSpot;
        this.nbInteraction = nbInteraction;
        this.lastInteractionDate = lastInteractionDate;
    }

    public int getNbInteraction() {
        return nbInteraction;
    }

    public void setNbInteraction(int nbInteraction) {
        this.nbInteraction = nbInteraction;
    }

    public LocalDateTime getLastInteractionDate() {
        return lastInteractionDate;
    }

    public void setLastInteractionDate(LocalDateTime lastInteractionDate) {
        this.lastInteractionDate = lastInteractionDate;
    }

    public ResourceSpot getResourceSpot() {
        return resourceSpot;
    }

    public void increaseInteractionCount() {
        this.nbInteraction++;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof ProfileRSInteraction prs
                && prs.getResourceSpotID() == this.getResourceSpotID();
    }

    @Override
    public int hashCode() {
        return this.resourceSpotID;
    }
}
