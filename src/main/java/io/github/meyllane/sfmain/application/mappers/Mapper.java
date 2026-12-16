package io.github.meyllane.sfmain.application.mappers;

import jakarta.persistence.EntityManager;

public interface Mapper<E, M> {
    M toModel(E entity);

    void updateEntity(EntityManager em, E entity, M model);
}
