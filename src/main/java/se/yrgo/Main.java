package se.yrgo;

import se.yrgo.entity.Author;
import se.yrgo.entity.Book;
import se.yrgo.entity.Reader;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("database");
        EntityManager em = emf.createEntityManager();

        em.getTransaction().begin();

        // Uppgift 1
        Author author1 = new Author("Alice Andersson", "Sverige");
        Author author2 = new Author("Bob Brown", "USA");
        Author author3 = new Author("Clara Chen", "Kina");

        Book book1 = new Book("Java Basics", "Teknik", 2020);
        Book book2 = new Book("Advanced Java", "Teknik", 2021);
        Book book3 = new Book("Fantasy Land", "Fantasy", 2019);
        Book book4 = new Book("Science Today", "Vetenskap", 2022);
        Book book5 = new Book("Mystery Night", "Deckare", 2020);

        author1.setBooks(new ArrayList<>());
        author2.setBooks(new ArrayList<>());
        author3.setBooks(new ArrayList<>());

        author1.getBooks().add(book1);
        author1.getBooks().add(book2);
        author2.getBooks().add(book3);
        author3.getBooks().add(book4);
        author3.getBooks().add(book5);

        Reader reader1 = new Reader("David", "david@email.com");
        Reader reader2 = new Reader("Emma", "emma@email.com");
        Reader reader3 = new Reader("Fredrik", "fredrik@email.com");

        reader1.setBooks(new ArrayList<>());
        reader2.setBooks(new ArrayList<>());
        reader3.setBooks(new ArrayList<>());

        reader1.getBooks().add(book1);
        reader1.getBooks().add(book3);
        reader2.getBooks().add(book2);
        reader2.getBooks().add(book4);
        reader3.getBooks().add(book5);
        reader3.getBooks().add(book3);

        em.persist(author1);
        em.persist(author2);
        em.persist(author3);

        em.persist(reader1);
        em.persist(reader2);
        em.persist(reader3);

        em.getTransaction().commit();

        // Uppgift 2
        Author foundAuthor = em.createQuery(
                "SELECT a FROM Author a WHERE a.name = :name", Author.class)
                .setParameter("name", "Alice Andersson")
                .getSingleResult();
        System.out.println("Böcker av Alice Andersson:");
        for (Book b : foundAuthor.getBooks()) {
            System.out.println(b.getTitle());
        }

        // Uppgift 3
        Book bookToFind = em.find(Book.class, 3L);
        List<Reader> readers = em.createQuery(
                "SELECT r FROM Reader r WHERE :book MEMBER OF r.books", Reader.class)
                .setParameter("book", bookToFind)
                .getResultList();
        System.out.println("Läsare som läst 'Fantasy Land':");
        for (Reader r : readers) {
            System.out.println(r.getName());
        }

        // Uppgift 4
        List<Author> authorsRead = em.createQuery(
                "SELECT DISTINCT a FROM Author a JOIN a.books b JOIN b.readers r", Author.class)
                .getResultList();
        System.out.println("Författare vars böcker har lästs av minst en läsare:");
        for (Author a : authorsRead) {
            System.out.println(a.getName());
        }

        // Uppgift 5
        List<Object[]> countResult = em.createQuery(
                "SELECT a.name, COUNT(b) FROM Author a JOIN a.books b GROUP BY a.name")
                .getResultList();
        System.out.println("Antal böcker per författare:");
        for (Object[] row : countResult) {
            System.out.println(row[0] + ": " + row[1]);
        }

        // Uppgift 6
        List<Book> fantasyBooks = em.createNamedQuery("Book.findByGenre", Book.class)
                .setParameter("genre", "Fantasy")
                .getResultList();
        System.out.println("Böcker i genren Fantasy:");
        for (Book b : fantasyBooks) {
            System.out.println(b.getTitle());
        }

        em.close();
        emf.close();
    }
}