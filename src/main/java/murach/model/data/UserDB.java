package murach.model.data;

import jakarta.persistence.*;
import murach.model.business.User;
import murach.model.util.DBUtil;

import java.sql.SQLException;
import java.util.concurrent.ExecutionException;

public class UserDB {

    public static void insert(User user) {
        EntityManager em = DBUtil.getEmf().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        trans.begin();
        try {
            em.persist(user);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
        } finally {
            em.close();
        }
    }

    public static void update(User user) {
        EntityManager em = DBUtil.getEmf().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        trans.begin();

        try {
            em.merge(user);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
        } finally {
            em.close();
        }
    }

    public static void delete(User user) {
        EntityManager em = DBUtil.getEmf().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        trans.begin();

        try {
            em.remove(user);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
        } finally {
            em.close();
        }
    }

    public static User selectUser(String email) {
        EntityManager em = DBUtil.getEmf().createEntityManager();
        String qString = "Select u From User u " + "Where u.email = :email";
        TypedQuery<User> query = em.createQuery(qString, User.class);
        query.setParameter("email", email);

        try {
            User user = query.getSingleResult();
            return user;
        } catch (NoResultException e) {
            System.out.println(e);
            return null;
        } finally {
            em.close();
        }
    }

    public static Boolean existUser(String email) {
        User user = selectUser(email);
        return user != null;
    }
}
