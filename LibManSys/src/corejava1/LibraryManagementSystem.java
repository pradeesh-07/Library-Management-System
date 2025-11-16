package corejava1;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

// -------- Book Class --------
class Book implements Serializable {
    private int id;
    private String title;
    private String author;
    private boolean isIssued;

    public Book(int id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isIssued = false;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isIssued() { return isIssued; }

    public void issue() { isIssued = true; }
    public void returned() { isIssued = false; }

    @Override
    public String toString() {
        return String.format("ID: %d | Title: %s | Author: %s | Status: %s",
                id, title, author, (isIssued ? "Issued" : "Available"));
    }
}

// -------- Library Class --------
class Library {
    private List<Book> books;
    private static final String FILE_NAME = "library.dat";

    public Library() {
        books = new ArrayList<>();
        loadFromFile();
    }

    // Add a book
    public void addBook(Book book) {
        books.add(book);
        saveToFile();
        System.out.println("✅ Book added successfully!");
    }

    // Search by ID
    public Book searchBookById(int id) {
        return books.stream().filter(b -> b.getId() == id).findFirst().orElse(null);
    }

    // Search by Title
    public List<Book> searchBookByTitle(String title) {
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Issue a book
    public void issueBook(int id) {
        Book book = searchBookById(id);
        if (book != null && !book.isIssued()) {
            book.issue();
            saveToFile();
            System.out.println("📕 Book issued successfully!");
        } else {
            System.out.println("⚠ Book not available or already issued.");
        }
    }

    // Return a book
    public void returnBook(int id) {
        Book book = searchBookById(id);
        if (book != null && book.isIssued()) {
            book.returned();
            saveToFile();
            System.out.println("📗 Book returned successfully!");
        } else {
            System.out.println("⚠ Book not found or not issued.");
        }
    }

    // Display all books
    public void displayBooks() {
        if (books.isEmpty()) {
            System.out.println("⚠ No books in the library.");
        } else {
            books.forEach(System.out::println);
        }
    }

    // Save to file
    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(books);
        } catch (IOException e) {
            System.out.println("⚠ Error saving data: " + e.getMessage());
        }
    }

    // Load from file
    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                books = (List<Book>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("⚠ Error loading data: " + e.getMessage());
            }
        }
    }
}

// -------- Main Program --------
public class LibraryManagementSystem {
    public static void main(String[] args) {
        Library library = new Library();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== 📚 Library Management System =====");
            System.out.println("1. Add Book");
            System.out.println("2. Search Book by ID");
            System.out.println("3. Search Book by Title");
            System.out.println("4. Issue Book");
            System.out.println("5. Return Book");
            System.out.println("6. Display All Books");
            System.out.println("7. Exit");
            System.out.print("👉 Enter choice: ");
            
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("⚠ Invalid input, enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    try {
                        System.out.print("Enter Book ID: ");
                        int id = Integer.parseInt(sc.nextLine());
                        System.out.print("Enter Book Title: ");
                        String title = sc.nextLine();
                        System.out.print("Enter Author Name: ");
                        String author = sc.nextLine();
                        library.addBook(new Book(id, title, author));
                    } catch (Exception e) {
                        System.out.println("⚠ Invalid input. Try again.");
                    }
                    break;

                case 2:
                    System.out.print("Enter Book ID: ");
                    int id = Integer.parseInt(sc.nextLine());
                    Book book = library.searchBookById(id);
                    if (book != null) System.out.println(book);
                    else System.out.println("⚠ Book not found.");
                    break;

                case 3:
                    System.out.print("Enter Book Title: ");
                    String title = sc.nextLine();
                    List<Book> results = library.searchBookByTitle(title);
                    if (results.isEmpty()) System.out.println("⚠ No matching books.");
                    else results.forEach(System.out::println);
                    break;

                case 4:
                    System.out.print("Enter Book ID to Issue: ");
                    id = Integer.parseInt(sc.nextLine());
                    library.issueBook(id);
                    break;

                case 5:
                    System.out.print("Enter Book ID to Return: ");
                    id = Integer.parseInt(sc.nextLine());
                    library.returnBook(id);
                    break;

                case 6:
                    library.displayBooks();
                    break;

                case 7:
                    System.out.println("👋 Exiting... Goodbye!");
                    sc.close();
                    System.exit(0);

                default:
                    System.out.println("⚠ Invalid choice.");
            }
        }
    }
}