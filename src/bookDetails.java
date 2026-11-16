/**
 * holds the details of one book: the 5-digit book ID, title, author's first and last name,
 * genre and sub-genre, reading status, summary and star rating.
 * every part of the program uses bookDetails for books, libraryDatabase saves them to the MySQL
 * database, digitalLibrary saves them to .txt files for the console version, and TRAGui and
 * libraryMenu show them to the user
 *
 * CEN 3024 - Software Development 1
 * November 16, 2026
 *
 * @author Francine Williams
 */
public class bookDetails {
    private int bookID;
    private String bookTitle;
    private String authorFirstName;
    private String authorLastName;
    private String bookGenre;
    private String bookSubGenre;
    private String readingStatus;
    private String bookSummary;
    private double bookRating;

    /**
     * initializing everything
     *
     * @param bookTitle the book title
     * @param authorFirstName the author's first name
     * @param authorLastName the author's last name
     * @param bookGenre the book genre
     * @param bookSubGenre the book sub-genre
     * @param readingStatus the reading status, like To Be Read
     * @param bookSummary the book summary
     * @param bookRating the book rating from 0 to 5 stars (0 means no rating)
     * @param bookID the 5-digit book ID, 0 for a new book that doesn't have an ID yet
     */
    public bookDetails(String bookTitle, String authorFirstName, String authorLastName, String bookGenre, String bookSubGenre, String readingStatus, String bookSummary, double bookRating, int bookID) {
        this.bookID = bookID;
        this.bookTitle = bookTitle;
        this.authorFirstName = authorFirstName;
        this.authorLastName = authorLastName;
        this.bookGenre = bookGenre;
        this.bookSubGenre = bookSubGenre;
        this.readingStatus = readingStatus;
        this.bookSummary = bookSummary;
        this.bookRating = bookRating;
    }

    /**
     * getter for book ID
     *
     * @return the book ID
     */
    public int getBookID() {
        return bookID;
    }

    /**
     * setter for book ID
     *
     * @param bookID the new book ID
     * @return the new book ID
     */
    public int setBookID(int bookID) {
        this.bookID = bookID;
        return this.bookID;
    }

    /**
     * getter for book title
     *
     * @return the book title
     */
    public String getBookTitle() {
        return bookTitle;
    }

    /**
     * setter for book title
     *
     * @param bookTitle the new book title
     * @return the new book title
     */
    public String setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
        return this.bookTitle;
    }

    /**
     * getter for author's first name
     *
     * @return the author's first name
     */
    public String getAuthorFirstName() {
        return authorFirstName;
    }

    /**
     * setter for author's first name
     *
     * @param authorFirstName the new author's first name
     * @return the new author's first name
     */
    public String setAuthorFirstName(String authorFirstName) {
        this.authorFirstName = authorFirstName;
        return this.authorFirstName;
    }

    /**
     * getter for author's last name
     *
     * @return the author's last name
     */
    public String getAuthorLastName() {
        return authorLastName;
    }

    /**
     * setter for author's last name
     *
     * @param authorLastName the new author's last name
     * @return the new author's last name
     */
    public String setAuthorLastName(String authorLastName) {
        this.authorLastName = authorLastName;
        return this.authorLastName;
    }

    /**
     * getter for book genre
     *
     * @return the book genre
     */
    public String getBookGenre() {
        return bookGenre;
    }

    /**
     * setter for book genre
     *
     * @param bookGenre the new book genre
     * @return the new book genre
     */
    public String setBookGenre(String bookGenre) {
        this.bookGenre = bookGenre;
        return this.bookGenre;
    }

    /**
     * getter for book sub-genre
     *
     * @return the book sub-genre
     */
    public String getBookSubGenre() {
        return bookSubGenre;
    }

    /**
     * setter for book sub-genre
     *
     * @param bookSubGenre the new book sub-genre
     * @return the new book sub-genre
     */
    public String setBookSubGenre(String bookSubGenre) {
        this.bookSubGenre = bookSubGenre;
        return this.bookSubGenre;
    }

    /**
     * getter for reading status
     *
     * @return the reading status
     */
    public String getReadingStatus() {
        return readingStatus;
    }

    /**
     * setter for reading status
     *
     * @param readingStatus the new reading status
     * @return the new reading status
     */
    public String setReadingStatus(String readingStatus) {
        this.readingStatus = readingStatus;
        return this.readingStatus;
    }

    /**
     * getter for book summary
     *
     * @return the book summary
     */
    public String getBookSummary() {
        return bookSummary;
    }

    /**
     * setter for book summary
     *
     * @param bookSummary the new book summary
     * @return the new book summary
     */
    public String setBookSummary(String bookSummary) {
        this.bookSummary = bookSummary;
        return this.bookSummary;
    }

    /**
     * getter for book rating
     *
     * @return the book rating
     */
    public double getBookRating() {
        return bookRating;
    }

    /**
     * setter for book rating
     *
     * @param bookRating the new book rating
     * @return the new book rating
     */
    public double setBookRating(double bookRating) {
        this.bookRating = bookRating;
        return this.bookRating;
    }
}

