import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;
/**
 * Phase 4 of the DMS project.
 * Instead of reading and writing .txt files, the libraries and books are kept in the
 * theReadersArchive MySQL database built with DataGrip.
 * Every change to the book or library is saved to the database.
 *
 * CEN 3024 - Software Development 1
 * December 10, 2026
 *
 * @author Francine Williams
 */
public class libraryDatabase {
    private static final String databaseName = "theReadersArchive";
    private static final String bookColumns = "bookID, bookTitle, authorFirstName, authorLastName, bookGenre, bookSubGenre, " +
            "readingStatus, bookSummary, bookRating";

    private Connection connection;
    private int activeLibraryID = -1;
    private String activeLibraryName = "";
    private boolean sortedByAuthor = false;

    /**
     * connects to theReadersArchive database on the server the user entered
     *
     * @param serverAddress the server address the user typed in, like localhost:3306
     * @param username the MySQL username the user typed in
     * @param password the MySQL password the user typed in
     * @throws SQLException if it can't connect to the server OR the username or password is wrong
     */
    public void connect(String serverAddress, String username, String password) throws SQLException {
        String databaseURL = "jdbc:mysql://" + serverAddress + "/" + databaseName;
        Connection newConnection = DriverManager.getConnection(databaseURL, username, password);
        disconnect();
        connection = newConnection;
        closeLibrary();
    }

    /**
     * closes connection to database when program closes
     */
    public void disconnect() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                // there is nothing else to do since the program is closing
            }
            connection = null;
        }
    }

    /**
     * return true if there is a connection to the database
     *
     * @return TRUE if there is a connection to the database
     */
    public boolean isDatabaseConnected() {
        try  {
            return connection != null && !connection.isClosed();
        } catch (SQLException ex) {
            return false;
        }
    }

    /**
     * returns the name of EVERY library in the database
     *
     * @return the names of EVERY library in the database
     * @throws SQLException if the database can't be read
     */
    public ArrayList<String> getLibraryNames() throws SQLException {
        ArrayList<String> libraryNames = new ArrayList<>();

        try (PreparedStatement query = connection.prepareStatement("SELECT libraryName FROM digitalLibraries ORDER BY libraryName")) {
            ResultSet resultSet = query.executeQuery();
            while (resultSet.next()) {
                libraryNames.add(resultSet.getString("libraryName"));
            }
        }
        return libraryNames;
    }

    /**
     * opens the library with this name OR creates a new one if it does not exist returns TRUE if a new
     * library was created
     *
     * @param libraryName the name of the library being opened or created
     * @return TRUE if a new library was created
     * @throws SQLException if the library can't be opened or created
     */
    public boolean openLibrary(String libraryName) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement("SELECT * FROM digitalLibraries WHERE libraryName = ?")) {
            query.setString(1, libraryName);
            ResultSet resultSet = query.executeQuery();
            if (resultSet.next()) {
                setActiveLibrary(resultSet.getInt("libraryID"), resultSet.getString("libraryName"));
                return false;
            }
        }

        try (PreparedStatement insert = connection.prepareStatement("INSERT INTO digitalLibraries (libraryName) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            insert.setString(1, libraryName);
            insert.executeUpdate();
            ResultSet newKeys = insert.getGeneratedKeys();
            newKeys.next();
            setActiveLibrary(newKeys.getInt(1), libraryName);
            return true;
        }
    }

    /**
     * deletes the active library and its books
     *
     * @throws SQLException if the library can't be deleted
     */
    public void deleteActiveLibrary() throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement("DELETE FROM digitalLibraries WHERE libraryID = ?")) {
            delete.setInt(1, activeLibraryID);
            delete.executeUpdate();
        }
        closeLibrary();
    }

    /**
     * returns every single book in the opened library in the order they were added OR by the author's
     * last name AFTER the library has been sorted
     *
     * @return every book in the opened library
     * @throws SQLException if the books can't be read
     */
    public ArrayList<bookDetails> getBookShelf() throws SQLException {
        ArrayList<bookDetails> bookShelf = new ArrayList<>();
        String bookOrder = sortedByAuthor ? "authorLastName, authorFirstName" : "orderAsAdded";

        try (PreparedStatement query = connection.prepareStatement("SELECT " + bookColumns + " FROM books JOIN authors ON books.authorID = authors.authorID WHERE libraryID = ? ORDER BY " + bookOrder)) {
            query.setInt(1, activeLibraryID);
            ResultSet resultSet = query.executeQuery();
            while (resultSet.next()) {
                bookShelf.add(readBook(resultSet));
            }
        }
        return bookShelf;
    }

    /**
     * returns the book with its ID from the opened library OR NULL if there is not an ID
     *
     * @param bookID the 5-digit book ID
     * @return the book with this ID OR NULL if there is not one
     * @throws SQLException if the book can't be read
     */
    public bookDetails getBookByID(int bookID) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement("SELECT " + bookColumns + " FROM books JOIN authors ON books.authorID = authors.authorID WHERE bookID = ? AND libraryID = ?")) {
            query.setInt(1, bookID);
            query.setInt(2, activeLibraryID);
            ResultSet resultSet = query.executeQuery();
            return resultSet.next() ? readBook(resultSet) : null;
        }
    }

    /**
     * the book is given a random 5-digit ID and saves it to the opened library, returns the book with
     * its NEW ID
     *
     * @param book the book being added, it gets a new random ID
     * @return the book with its NEW ID
     * @throws SQLException if the book can't be saved
     */
    public bookDetails addNewBook(bookDetails book) throws SQLException {
        int uniqueID;
        do {
            uniqueID = ThreadLocalRandom.current().nextInt(10000, 100000);
        } while (bookIDExists(uniqueID));
        book.setBookID(uniqueID);

        int authorID = getAuthorID(book.getAuthorFirstName(), book.getAuthorLastName());

        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO books (bookID, bookTitle, authorID, bookGenre, bookSubGenre, "
                        + "readingStatus, bookSummary, bookRating, libraryID) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            insert.setInt(1, book.getBookID());
            insert.setString(2, book.getBookTitle());
            insert.setInt(3, authorID);
            insert.setString(4, book.getBookGenre());
            insert.setString(5, book.getBookSubGenre());
            insert.setString(6, book.getReadingStatus());
            insert.setString(7, book.getBookSummary());
            insert.setDouble(8, book.getBookRating());
            insert.setInt(9, activeLibraryID);
            insert.executeUpdate();
        }
        return book;
    }

    /**
     * saves the edited book details that is already in the database
     *
     * @param book the book with its edited details
     * @throws SQLException if the changes can't be saved
     */
    public void updateBook(bookDetails book) throws SQLException {
        int authorID = getAuthorID(book.getAuthorFirstName(), book.getAuthorLastName());

        try (PreparedStatement update = connection.prepareStatement(
                "UPDATE books SET bookTitle = ?, authorID = ?, bookGenre = ?, "
                        + "bookSubGenre = ?, readingStatus = ?, bookSummary = ?, bookRating = ? "
                        + "WHERE bookID = ? AND libraryID = ?")) {

            update.setString(1, book.getBookTitle());
            update.setInt(2, authorID);
            update.setString(3, book.getBookGenre());
            update.setString(4, book.getBookSubGenre());
            update.setString(5, book.getReadingStatus());
            update.setString(6, book.getBookSummary());
            update.setDouble(7, book.getBookRating());
            update.setInt(8, book.getBookID());
            update.setInt(9, activeLibraryID);
            update.executeUpdate();
        }
    }

    /**
     * deletes the book with this book ID from the opened library, returns TRUE if it was removed
     *
     * @param bookID the 5-digit book ID of the book being removed
     * @return TRUE if it was removed
     * @throws SQLException if the book can't be deleted
     */
    public boolean removeBookByID(int bookID) throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement("DELETE FROM books WHERE bookID = ? AND libraryID = ?")) {
            delete.setInt(1, bookID);
            delete.setInt(2, activeLibraryID);
            return delete.executeUpdate() > 0;
        }
    }

    /**
     * sorting custom feature, sorts the table by author's last name A-Z
     */
    public void sortLibraryByAuthorLastName() {
        sortedByAuthor = true;
    }

    /**
     * returns TRUE if a library is currently opened
     *
     * @return TRUE if a library is currently opened
     */
    public boolean isLibraryOpen() {
        return activeLibraryID != -1;
    }

    /**
     * returns the opened library's name the way it was first created example: My Cozy Library was
     * created first, typed my cozy library returns My Cozy Library to Current Library text
     *
     * @return the opened library's name
     */
    public String getActiveLibraryName() {
        return activeLibraryName;
    }

    /**
     * remembers which library is opened and its books are sorted in the order they were added
     *
     * @param libraryID the library's ID in the database, -1 means no library is opened
     * @param libraryName the library's name
     */
    private void setActiveLibrary(int libraryID, String libraryName) {
        activeLibraryID = libraryID;
        activeLibraryName = libraryName;
        sortedByAuthor = false;
    }

    /**
     * "forgets" the opened library after it is deleted OR when connecting to a database
     */
    private void closeLibrary() {
        setActiveLibrary(-1, "");
    }

    /**
     * returns TRUE IF any book in the database already used this ID
     *
     * @param bookID the 5-digit book ID being checked
     * @return TRUE if any book already used this ID
     * @throws SQLException if the database can't be read
     */
    private boolean bookIDExists(int bookID) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement("SELECT 1 FROM books WHERE bookID = ?")) {
            query.setInt(1, bookID);
            return query.executeQuery().next();
        }
    }
    /**
     * returns the author's ID from the authors table OR adds them as a new author if they are not
     * in the database yet, so each author is only stored once
     *
     * @param firstName the author's first name
     * @param lastName the author's last name
     * @return the author's ID, the existing one OR the new one MySQL created
     * @throws SQLException if the author can't be read or saved
     */
    private int getAuthorID(String firstName, String lastName) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT authorID FROM authors WHERE authorFirstName = ? AND authorLastName = ?")) {
            query.setString(1, firstName);
            query.setString(2, lastName);
            ResultSet resultSet = query.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("authorID");
            }
        }

        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO authors (authorFirstName, authorLastName) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            insert.setString(1, firstName);
            insert.setString(2, lastName);
            insert.executeUpdate();
            ResultSet newKeys = insert.getGeneratedKeys();
            newKeys.next();
            return newKeys.getInt(1);
        }
    }

    /**
     * changes current row of a query into a bookDetails object
     *
     * @param resultSet the current row of the query
     * @return the book from that row
     * @throws SQLException if the row can't be read
     */
    private bookDetails readBook(ResultSet resultSet) throws SQLException {
        return new bookDetails(
                resultSet.getString("bookTitle"),
                resultSet.getString("authorFirstName"),
                resultSet.getString("authorLastName"),
                resultSet.getString("bookGenre"),
                resultSet.getString("bookSubGenre"),
                resultSet.getString("readingStatus"),
                resultSet.getString("bookSummary"),
                resultSet.getDouble("bookRating"),
                resultSet.getInt("bookID")
        );
    }


}
