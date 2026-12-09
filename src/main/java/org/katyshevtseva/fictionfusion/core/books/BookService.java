package org.katyshevtseva.fictionfusion.core.books;

import org.katyshevtseva.fictionfusion.core.Dao;
import org.katyshevtseva.fictionfusion.core.books.model.Author;
import org.katyshevtseva.fictionfusion.core.books.model.Book;
import org.katyshevtseva.fictionfusion.core.books.model.BookAction;
import org.katyshevtseva.fictionfusion.core.books.model.BookGrade;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BookService {

    public static void save(Book existing, String name, Author author, BookAction action, BookGrade grade, Date date) {
        if (name == null || author == null || action == null) {
            throw new RuntimeException();
        }
        if (existing != null && !existing.getAuthor().equals(author)) {
            throw new RuntimeException();
        }

        name = name.trim();
        if (existing == null) {
            existing = new Book(name, author, action, date, grade);
            Dao.saveNew(existing);
        } else {
            existing.setValues(name, action, date, grade);
            Dao.saveEdited(existing);
        }
    }

    public static List<Book> find(Author author, String searchString) {
        return Dao.findBooks(author, searchString);
    }

    /**
     * Все книги, сгруппированные по автору: один запрос вместо запроса на каждого автора.
     */
    public static Map<Long, List<Book>> getAllGroupedByAuthor() {
        return Dao.getAllBooks().stream()
                .filter(book -> book.getAuthor() != null && book.getAuthor().getId() != null)
                .collect(Collectors.groupingBy(book -> book.getAuthor().getId(),
                        LinkedHashMap::new, Collectors.toList()));
    }
}
