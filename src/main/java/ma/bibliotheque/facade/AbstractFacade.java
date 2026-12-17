
package ma.bibliotheque.facade;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaQuery;

import java.util.List;

public abstract class AbstractFacade<T> {

    private final Class<T> entityClass;

    @PersistenceContext(unitName = "BibliothequePU")
    protected EntityManager em;

    public AbstractFacade(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    protected EntityManager getEntityManager() {
        return em;
    }

    // CREATE
    public void create(T entity) {
        em.persist(entity);
    }

    // UPDATE
    public void edit(T entity) {
        em.merge(entity);
    }

    // DELETE
    public void remove(T entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }

    // READ BY ID
    public T find(Object id) {
        return em.find(entityClass, id);
    }

    // READ ALL
    public List<T> findAll() {
        CriteriaQuery<T> cq =
                em.getCriteriaBuilder().createQuery(entityClass);

        cq.select(cq.from(entityClass));

        return em.createQuery(cq).getResultList();
    }

    // COUNT
    public long count() {
        CriteriaQuery<Long> cq =
                em.getCriteriaBuilder().createQuery(Long.class);

        cq.select(
                em.getCriteriaBuilder().count(
                        cq.from(entityClass)
                )
        );

        return em.createQuery(cq).getSingleResult();
    }
}
