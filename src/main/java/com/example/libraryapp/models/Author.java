package com.example.libraryapp.models;

public class Author {
    private int id;
    private String lastName;
    private String firstName;
    private String middleName;
    private String birthDate;
    private String country;

    public Author(int id, String lastName, String firstName, String middleName, String birthDate, String country) {
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
        this.birthDate = birthDate;
        this.country = country;
    }

    // Только геттеры
    public int getId() { return id; }
    public String getLastName() { return lastName; }
    public String getFirstName() { return firstName; }
    public String getMiddleName() { return middleName; }
    public String getBirthDate() { return birthDate; }
    public String getCountry() { return country; }
}
