package model;

public class ProgrammingLanguage {

    private int id;
    private String name;
    private int yearCreated;
    private String author;
    private int categoryId;
    private String categoryName;
    private String description;
    private String exampleCode;

    public ProgrammingLanguage(
            int id,
            String name,
            int yearCreated,
            String author,
            int categoryId,
            String categoryName,
            String description,
            String exampleCode) {

        this.id = id;
        this.name = name;
        this.yearCreated = yearCreated;
        this.author = author;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.exampleCode = exampleCode;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getYearCreated() {
        return yearCreated;
    }

    public String getAuthor() {
        return author;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getDescription() {
        return description;
    }

    public String getExampleCode() {
        return exampleCode;
    }
}