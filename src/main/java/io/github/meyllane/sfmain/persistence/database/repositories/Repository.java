package io.github.meyllane.sfmain.persistence.database.repositories;

import io.github.meyllane.sfmain.application.mapper.Mapper;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.errors.SFException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import org.hibernate.SessionFactory;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.query.SelectionQuery;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class Repository<E, M extends Identifiable> {
    private final SessionFactory sessionFactory;
    private final Mapper<E, M> mapper;
    private final Supplier<E> supplier;
    private final String graphName;
    private final Class<E> type;

    public Repository(SessionFactory sessionFactory, Class<E> type, Mapper<E, M> mapper, Supplier<E> supplier, String graphPath) {
        this.sessionFactory = sessionFactory;
        this.mapper = mapper;
        this.supplier = supplier;
        this.graphName = graphPath;
        this.type = type;
    }

    public Set<M> getAll() {
        return sessionFactory.fromTransaction(session -> {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<E> cq = cb.createQuery(type);
            cq.select(cq.from(type));

            SelectionQuery<E> query = session.createSelectionQuery(cq);

            if (graphName != null) {
                query.setHint("jakarta.persistence.fetchgraph", session.getEntityGraph(graphName));
            }

            return query.getResultList().stream()
                    .map(mapper::toModel)
                    .collect(Collectors.toSet());
        });
    }

    public void update(M model) {
        sessionFactory.inTransaction(session -> {
            HashMap<String, Object> hints = new HashMap<>();
            if (graphName != null) {
                hints.put(GraphSemantic.FETCH.getJakartaHintName(), session.getEntityGraph(graphName));
            }
            E entity = session.find(type, model.getId(), Map.of(GraphSemantic.FETCH.getJakartaHintName(), hints));

            mapper.updateEntity(session, entity, model);

            try {
                session.flush();
            } catch (Exception e) {
                if (e instanceof ConstraintViolationException ex) {
                    String message = "Le paramètre " + ex.getConstraintName() + " existe déjà avec cette valeur et doit être unique.";
                    throw new SFException(message, ex);
                }
                throw new RuntimeException(e);
            }
        });
    }

    public M create(M model) {
        return sessionFactory.fromTransaction(session -> {
            E entity = supplier.get();
            mapper.updateEntity(session, entity, model);

            try {
                session.persist(entity);
                session.flush();
            } catch (Exception e) {
                if (e instanceof ConstraintViolationException ex) {
                    String message = "Le paramètre " + ex.getConstraintName() + " existe déjà avec cette valeur et doit être unique.";
                    throw new SFException(message, ex);
                }
                throw new RuntimeException(e);
            }

            return mapper.toModel(entity);
        });
    }

    public void delete(M model) {
        sessionFactory.inTransaction(session -> {
            E entity = session.getReference(type, model.getId());
            session.remove(entity);
        });
    }
}
