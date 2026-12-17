package org.example.repository;

import org.example.entity.Alumno;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class AlumnoRepository {

    private final SessionFactory sessionFactory;

    public AlumnoRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void guardar(Alumno alumno) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.persist(alumno);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }

    public List<Alumno> listarTodos() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM Alumno", Alumno.class).getResultList();
        }
    }

    public Optional<Alumno> buscarPorNombre(String nombre) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "FROM Alumno a WHERE lower(a.nombre) = lower(:nombre)", Alumno.class)
                    .setParameter("nombre", nombre)
                    .uniqueResultOptional();
        }
    }
}
