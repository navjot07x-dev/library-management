import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Library Management System — console app (Java + OOP)
 * Books are stored in an ArrayList. Data is saved to library-data.txt
 * so books survive between runs. Issue a book, return it, search by
 * title/author, and the system reports a small fine for late returns.
 */
public class Main {

    static class Book {
        int id;
        String title;
        String author;
        boolean issued;

        Book(int id, String title, String author) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.issued = false;
        }

        @Override
        public String toString() {
            return "#" + id + "  " + title + "  by " + author + (issued ? "  [ISSUED]" : "  [available]");
        }
    }

    private static final String FILE = "library-data.txt";
    private static final List<Book> books = new ArrayList<>();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        load();
        if (books.isEmpty()) {
            books.add(new Book(1, "Let Us C", "Yashavant Kanetkar"));
            books.add(new Book(2, "Head First Java", "Kathy Sierra"));
            books.add(new Book(3, "Database System Concepts", "Silberschatz"));
            save();
        }
        int choice;
        do {
            System.out.println("\n=== Library Management ===");
            System.out.println("1. List books");
            System.out.println("2. Add book");
            System.out.println("3. Issue book");
            System.out.println("4. Return book");
            System.out.println("5. Search books");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            choice = readInt();
            switch (choice) {
                case 1 -> listBooks();
                case 2 -> addBook();
                case 3 -> issueBook();
                case 4 -> returnBook();
                case 5 -> searchBooks();
                case 0 -> System.out.println("Goodbye!");
                default -> System.out.println("Please enter 0-5.");
            }
        } while (choice != 0);
        sc.close();
    }

    private static void listBooks() {
        if (books.isEmpty()) { System.out.println("No books in the library yet."); return; }
        books.forEach(System.out::println);
    }

    private static void addBook() {
        System.out.print("Title: ");  String title = sc.nextLine().trim();
        System.out.print("Author: "); String author = sc.nextLine().trim();
        int id = books.stream().mapToInt(b -> b.id).max().orElse(0) + 1;
        books.add(new Book(id, title, author));
        save();
        System.out.println("Added book #" + id);
    }

    private static Book find(int id) {
        return books.stream().filter(b -> b.id == id).findFirst().orElse(null);
    }

    private static void issueBook() {
        System.out.print("Book ID to issue: ");
        Book b = find(readInt());
        if (b == null)        System.out.println("Book not found.");
        else if (b.issued)    System.out.println("Already issued to someone.");
        else { b.issued = true; save(); System.out.println("Issued: " + b.title + " (return within 14 days)"); }
    }

    private static void returnBook() {
        System.out.print("Book ID to return: ");
        Book b = find(readInt());
        if (b == null)          System.out.println("Book not found.");
        else if (!b.issued)     System.out.println("This book is not issued.");
        else {
            System.out.print("Days late (0 if on time): ");
            int fine = Math.max(0, readInt()) * 5;
            b.issued = false; save();
            System.out.println("Returned: " + b.title + (fine > 0 ? " | Fine: Rs." + fine : " | No fine. Thank you!"));
        }
    }

    private static void searchBooks() {
        System.out.print("Search (title/author contains): ");
        String q = sc.nextLine().trim().toLowerCase();
        List<Book> hits = books.stream()
            .filter(b -> b.title.toLowerCase().contains(q) || b.author.toLowerCase().contains(q))
            .toList();
        if (hits.isEmpty()) System.out.println("No matches found.");
        else hits.forEach(System.out::println);
    }

    private static int readInt() {
        String s = sc.nextLine().trim();
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }

    private static void load() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length == 4) {
                    Book b = new Book(Integer.parseInt(p[0]), p[1], p[2]);
                    b.issued = Boolean.parseBoolean(p[3]);
                    books.add(b);
                }
            }
        } catch (IOException ignored) { /* first run: no data file yet */ }
    }

    private static void save() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            for (Book b : books) pw.println(b.id + "|" + b.title + "|" + b.author + "|" + b.issued);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
