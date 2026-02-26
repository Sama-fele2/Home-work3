import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Book {
    String title;
    String author;
    String isbn;
    int copies;

    public Book(String title, String author, String isbn, int copies) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.copies = copies;
    }
}

class FileReaderThread extends Thread {
    private final String filePath;
    private final List<Book> bookCatalog;

    public FileReaderThread(String filePath, List<Book> bookCatalog) {
        this.filePath = filePath;
        this.bookCatalog = bookCatalog;
    }

    @Override
    public void run() {
        try {
            readCatalogFile();
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + filePath);
        }
    }

    private void readCatalogFile() throws FileNotFoundException {
        Scanner scanner = new Scanner(new File(filePath));
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            parseLine(line);
        }
        scanner.close();
    }

    private void parseLine(String line) {
        String[] parts = line.split(":");
        if (parts.length != 4) {
            System.out.println("Invalid format: " + line);
            return;
        }

        String title = parts[0];
        String author = parts[1];
        String isbn = parts[2];
        int copies;

        try {
            copies = Integer.parseInt(parts[3]);
            if (copies < 0) {
                System.out.println("Invalid number of copies for line: " + line);
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format for line: " + line);
            return;
        }

        synchronized (bookCatalog) {
            bookCatalog.add(new Book(title, author, isbn, copies));
            System.out.println("Book added: " + title + " by " + author);
        }
    }
}

class OperationAnalyzerThread extends Thread {
    private final List<Book> bookCatalog;

    public OperationAnalyzerThread(List<Book> bookCatalog) {
        this.bookCatalog = bookCatalog;
    }

    @Override
    public void run() {
        analyzeOperations();
    }

    private void analyzeOperations() {
        synchronized (bookCatalog) {
            System.out.println("Total books in catalog: " + bookCatalog.size());
            
        }
    }
}

public class MultiThreadedLibraryBookTracker {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java MultiThreadedLibraryBookTracker <catalogFile>");
            return;
        }

        String catalogFile = args[0];
        List<Book> bookCatalog = new ArrayList<>();

        
        FileReaderThread fileReaderThread = new FileReaderThread(catalogFile, bookCatalog);
        OperationAnalyzerThread operationAnalyzerThread = new OperationAnalyzerThread(bookCatalog);

        fileReaderThread.start();

        try {
            fileReaderThread.join(); 
        } catch (InterruptedException e) {
            System.out.println("Thread interrupted: " + e.getMessage());
        }

        operationAnalyzerThread.start();

        try {
            operationAnalyzerThread.join(); 
        } catch (InterruptedException e) {
            System.out.println("Thread interrupted: " + e.getMessage());
        }
    }
}