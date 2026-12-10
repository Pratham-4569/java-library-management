import java.util.*;
import java.nio.file.*;
import java.io.IOException;

public class LibraryApp {
    static class Book {
        final int id;
        String title, author;
        boolean issued;
        Book(int id, String title, String author, boolean issued) {
            this.id = id; this.title = title; this.author = author; this.issued = issued;
        }
        public String toString() {
            return id + " | " + title + " | " + author + " | " + (issued ? "Issued" : "Available");
        }
    }
    private final List<Book> books = new ArrayList<>();
    private final Scanner input = new Scanner(System.in);
    private final Path file = Paths.get("books.tsv");
    private String ask(String prompt) {
        System.out.print(prompt); return input.nextLine().trim();
    }
    private Book find(int id) {
        return books.stream().filter(b -> b.id == id).findFirst().orElseThrow(() -> new IllegalArgumentException("Book not found"));
    }
    private String field(String prompt) {
        String s = ask(prompt);
        if (s.isEmpty() || s.contains("\t")) throw new IllegalArgumentException("Enter nonempty text without tabs");
        return s;
    }
    private void load() throws IOException {
        if (!Files.exists(file)) return;
        for (String line : Files.readAllLines(file)) {
            String[] p = line.split("\t", -1);
            if (p.length != 4) throw new IOException("Invalid record: " + line);
            books.add(new Book(Integer.parseInt(p[0]), p[1], p[2], Boolean.parseBoolean(p[3])));
        }
    }
    private void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Book b : books) lines.add(b.id + "\t" + b.title + "\t" + b.author + "\t" + b.issued);
        Files.write(file, lines);
    }
    private void run() throws IOException {
        load();
        while (true) {
            System.out.println("\n1 Add | 2 List | 3 Search | 4 Edit | 5 Issue | 6 Return | 7 Delete | 0 Exit");
            try {
                String choice = ask("Choice: ");
                switch (choice) {
                    case "1": {
                        int id = Integer.parseInt(ask("ID: "));
                        if (id <= 0 || books.stream().anyMatch(b -> b.id == id)) throw new IllegalArgumentException("Use a unique positive ID");
                        books.add(new Book(id, field("Title: "), field("Author: "), false)); break;
                    }
                    case "2": books.forEach(System.out::println); continue;
                    case "3": {
                        String q = ask("Title or author: ").toLowerCase(Locale.ROOT);
                        books.stream().filter(b -> (b.title + " " + b.author).toLowerCase(Locale.ROOT).contains(q)).forEach(System.out::println); continue;
                    }
                    case "4": {
                        Book b = find(Integer.parseInt(ask("ID: ")));
                        String title = field("New title: "), author = field("New author: ");
                        b.title = title; b.author = author; break;
                    }
                    case "5": case "6": {
                        Book b = find(Integer.parseInt(ask("ID: ")));
                        boolean issue = choice.equals("5");
                        if (b.issued == issue) throw new IllegalArgumentException("Book already in requested state");
                        b.issued = issue; break;
                    }
                    case "7": {
                        Book b = find(Integer.parseInt(ask("ID: ")));
                        if (b.issued) throw new IllegalArgumentException("Return the book first");
                        books.remove(b); break;
                    }
                    case "0": return;
                    default: System.out.println("Invalid choice"); continue;
                }
                save(); System.out.println("Saved successfully");
            } catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
        }
    }
    public static void main(String[] args) {
        try { new LibraryApp().run(); }
        catch (IOException | IllegalArgumentException e) { System.err.println("Storage error: " + e.getMessage()); }
    }
}
