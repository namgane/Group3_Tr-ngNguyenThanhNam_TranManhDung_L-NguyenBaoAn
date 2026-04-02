package models;

public class Book {
    private int id;
    private String subject;
    private String title;
    private String author;
    private String publisher;
    private int copyright;
    private int edition;
    private int pages;
    private int copies;
    private String isbn;
    private String library;
    private int available;
    private String shelf;

    public Book() {}

    public Book(int id, String subject, String title, String author, String publisher,
                int copyright, int edition, int pages, int copies, String isbn,
                String library, int available, String shelf) {
        this.id        = id;
        this.subject   = subject;
        this.title     = title;
        this.author    = author;
        this.publisher = publisher;
        this.copyright = copyright;
        this.edition   = edition;
        this.pages     = pages;
        this.copies    = copies;
        this.isbn      = isbn;
        this.library   = library;
        this.available = available;
        this.shelf     = shelf;
    }

    public int    getId()          { return id; }
    public String getSubject()     { return subject; }
    public String getTitle()       { return title; }
    public String getAuthor()      { return author; }
    public String getPublisher()   { return publisher; }
    public int    getCopyright()   { return copyright; }
    public int    getEdition()     { return edition; }
    public int    getPages()       { return pages; }
    public int    getCopies()      { return copies; }
    public String getIsbn()        { return isbn; }
    public String getLibrary()     { return library; }
    public int    getAvailable()   { return available; }
    public String getShelf()       { return shelf; }

    public void setId(int id)               { this.id = id; }
    public void setSubject(String subject)  { this.subject = subject; }
    public void setTitle(String title)      { this.title = title; }
    public void setAuthor(String author)    { this.author = author; }
    public void setPublisher(String p)      { this.publisher = p; }
    public void setCopyright(int c)         { this.copyright = c; }
    public void setEdition(int e)           { this.edition = e; }
    public void setPages(int p)             { this.pages = p; }
    public void setCopies(int copies)       { this.copies = copies; }
    public void setIsbn(String isbn)        { this.isbn = isbn; }
    public void setLibrary(String library)  { this.library = library; }
    public void setAvailable(int available) { this.available = available; }
    public void setShelf(String shelf)      { this.shelf = shelf; }

    public boolean isAvailable() { return available > 0; }

    @Override
    public String toString() { return title + " - " + author; }
}
