import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;


/**
 * keeps the books for the console version (libraryMenu), each digital library is saved as a .txt
 * file in the user's directory.
 * each line in the text file holds one book, with the book details split up by |, and every change
 * is saved to the file right away. the GUI uses libraryDatabase instead
 *
 * CEN 3024 - Software Development 1
 * November 16, 2026
 *
 * @author Francine Williams
 */
public class digitalLibrary {
    private String activeLibraryFile = "";
    private ArrayList<bookDetails> bookShelf;

    /**
     * returns a copy of the book shelf so the books can't be changed from outside this class
     *
     * @return a copy of the book shelf
     */
    public ArrayList<bookDetails> getBookShelf() {
        return new ArrayList<>(bookShelf);
    }

    /**
     * starts with an empty book shelf
     */
    public digitalLibrary() {
        bookShelf = new ArrayList<bookDetails>();
    }

    /**
     * finding and listing digital library files using universal user.dir and searching user's
     * directory, used by main menu option 1 when loading or creating a new digital library
     *
     * @return how many libraries were found, 0 if there are none
     */
    public int displayLibraries() {
        java.io.File dir = new java.io.File(System.getProperty("user.dir"));
        java.io.File[] existingFiles = dir.listFiles((d, name) -> name.endsWith(".txt"));

        if (existingFiles ==  null || existingFiles.length == 0) {
            System.out.println("\nNo libraries found");
            return 0;
        }
        // listing all digital library archives for user to view when loading or creating a new digital library through main menu option 1
        System.out.println("\n-*-*- Current Digital Library Archives -*-*-");
        int count = 1;
        for (java.io.File file : existingFiles) {
            String displayName = file.getName().replace(".txt", "");

            if (file.getName().equals(this.activeLibraryFile) || file.getAbsolutePath().equals(this.activeLibraryFile)) {
                System.out.println("[" + count + "]" + " ⊹ " + displayName + " (Active Collection) ✦");
            } else {
                System.out.println("[" + count + "]" + " ⊹ " + displayName);
            }
            count++;
        }
            return existingFiles.length;
        }

    /**
     * 5 digit int bookID, with a random number instead of leading with 10000, then the book is
     * added to the book shelf and saved to the file
     *
     * @param book the book being added
     * @return the book with its new ID
     */
    public bookDetails addNewBook(bookDetails book) {
        int uniqueID = 0;
        boolean isDuplicateID;

        do {
            uniqueID = ThreadLocalRandom.current().nextInt(10000, 100000);
            isDuplicateID = false;
            for (bookDetails currentBook : bookShelf) {
                if (currentBook.getBookID() == uniqueID) {
                    isDuplicateID = true;
                    break;
                }
            }
        } while (isDuplicateID);
        book.setBookID(uniqueID);
        bookShelf.add(book);
        saveBookShelfToFile();
        return book;
    }

    /**
     * if book exists using bookId
     *
     * @param bookID the 5-digit book ID
     * @return the book if it exists OR null if it does NOT exist
     */
    public bookDetails getBookByID(int bookID) {
        for (bookDetails book : bookShelf) {
            if (book.getBookID() == bookID)
                // if the book exists
                return book;
        }
        // if the book does NOT exist
        return null;
    }

    /**
     * removing books, the file is updated when a book is removed
     *
     * @param bookID the 5-digit book ID of the book being removed
     * @return true if the book was removed
     */
    public boolean removeBookByID(int bookID) {
        bookDetails removeBook = getBookByID(bookID);
        if (removeBook != null) {
            bookShelf.remove(removeBook);
            // update database when a book is removed
            saveBookShelfToFile();
            return true;
        }
        return false;
    }

    /**
     * saves the book shelf to the active library file, each line in text file holds the book
     * details information
     *
     * @return true if it was saved, false if there is no active library or there was an error
     *         writing to file
     */
    public boolean saveBookShelfToFile() {

        if (activeLibraryFile == null || activeLibraryFile.isEmpty()) {
            System.out.println("There is no active library file selected!\n");
            return false;
        }

        try (BufferedWriter writer = new BufferedWriter (new FileWriter(activeLibraryFile))) {
            for (bookDetails book : bookShelf) {
                writer.write(
                        book.getBookID() + "|" +
                                book.getBookTitle() + "|" +
                                book.getAuthorFirstName() + "|" +
                                book.getAuthorLastName() + "|" +
                                book.getBookGenre() + "|" +
                                book.getBookSubGenre() + "|" +
                                book.getReadingStatus() + "|" +
                                book.getBookSummary() + "|" +
                                book.getBookRating());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("There was an error writing to file.");
            return false;
        }
    }

    /**
     * loads the books from a library file onto the bookShelf, if the file doesn't exist yet the
     * shelf stays empty for the new library
     *
     * @param fileName the library file name, like Cozy Reads.txt
     * @return true if the library was loaded OR is new, false if there was an error reading file
     */
    public boolean loadBookShelfFromFile(String fileName) {
        this.bookShelf.clear();
        this.activeLibraryFile = fileName;

        // to avoid the output There was an error writing to file, verify the file exists first then return nothing
        java.io.File file = new java.io.File(activeLibraryFile);

        if (!file.exists()) {
            return true;
        }

        try (BufferedReader reader = new BufferedReader (new FileReader(activeLibraryFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split("\\|");

            // all book details fields
                if  (fields.length == 9) {
                    int bookID = Integer.parseInt(fields[0]);
                    String bookTitle = fields[1];
                    String authorFirstName = fields[2];
                    String authorLastName = fields[3];
                    String bookGenre = fields[4];
                    String bookSubGenre = fields[5];
                    String readingStatus = fields[6];
                    String bookSummary = fields[7];
                    double bookRating = Double.parseDouble(fields[8]);

                    bookDetails savedBook = new bookDetails(bookTitle, authorFirstName, authorLastName, bookGenre, bookSubGenre, readingStatus, bookSummary, bookRating, bookID);
                    bookShelf.add(savedBook);
                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("There was an error reading file.");
            return false;
        }
    }

    /**
     * if shelf is empty
     *
     * @return true if there are no books
     */
    public boolean ifShelfIsEmpty() {
        return bookShelf.isEmpty();
    }

    /**
     * viewing full library, prints out the book details like the title and author's name
     *
     * @return how many books were printed
     */
    public int viewDigitalLibrary() {
        if (bookShelf.isEmpty()) {
            System.out.println("There are no books currently in the library.");
            return 0;
        }
        // will print out the book details like the title an author's name
        int count = 0;
        for (bookDetails book : bookShelf) {
            System.out.println("⊹ Book ID: " + book.getBookID() +
                    "\n⊹ Title: " + book.getBookTitle() +
                    "\n⊹ Written by: " + book.getAuthorFirstName() + " " + book.getAuthorLastName() +
                    "\n⊹ Genre and Subgenre: " + book.getBookGenre() + ", "+ book.getBookSubGenre() +
                    "\n⊹ Star Rating: " + book.getBookRating() + " / 5 Stars" +
                    "\n⊹ Reading Status: " + book.getReadingStatus() +
                    "\n⊹ Summary: " + book.getBookSummary() + "\n");
            count++;
        }
        return count;
    }

    /**
     * sorting by author's last name, if the last names are the same it sorts by first name, then
     * saves the sort order to the file
     *
     * @return how many books are in the library
     */
    public int sortLibraryByAuthorLastName() {
        if (bookShelf.size() > 1) {
            bookShelf.sort((book1, book2) -> {
                int compareAuthorLastName = book1.getAuthorLastName().compareToIgnoreCase(book2.getAuthorLastName());

                // fallback to sorting books by author first name if their last names are identical
                if (compareAuthorLastName == 0) {
                    return book1.getAuthorFirstName().compareToIgnoreCase(book2.getAuthorFirstName());
                }
                return compareAuthorLastName;
            });
            // saving the sort order to the file
            saveBookShelfToFile();
        }
        return bookShelf.size();
    }

    /**
     * deleting digital library by clearing the book shelf (libraryMenu deletes the file)
     */
    public void deleteDigitalLibrary() {
        this.bookShelf.clear();
    }

    /**
     * which library is active
     *
     * @return the active library file name, empty if there isn't one
     */
    public String getActiveLibraryFile() {
        return this.activeLibraryFile;
    }

    /**
     * reset active library
     */
    public void resetActiveLibrary() {
        this.activeLibraryFile = "";
    }
}
