package io.github.meyllane.sfmain.application.models;

import java.time.LocalDateTime;
import java.util.Objects;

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
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ProfileRSInteraction that = (ProfileRSInteraction) o;
        return Objects.equals(resourceSpot, that.resourceSpot);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(resourceSpot);
    }
}
