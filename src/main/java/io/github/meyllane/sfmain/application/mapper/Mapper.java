package io.github.meyllane.sfmain.application.mapper;

import jakarta.persistence.EntityManager;

public interface Mapper<E, M> {
    public abstract M toModel(E entity);

    public abstract void updateEntity(EntityManager em, E entity, M model);
}
