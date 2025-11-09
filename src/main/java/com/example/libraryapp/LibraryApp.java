package com.example.libraryapp;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import javax.sound.sampled.*;
import java.io.File;
import java.util.List;

public class LibraryApp extends Application {

    private TableView<Book> table;
    private ObservableList<Book> bookData;
    private DatabaseHandler dbHandler;
    private Clip audioClip;
    private boolean isMusicPlaying = false;

    // Элементы управления
    private TextField titleField, authorField, yearField, genreField, searchField;
    private CheckBox availableCheckBox;
    private ComboBox<String> sortComboBox;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        dbHandler = new DatabaseHandler();
        try {
            dbHandler.connect();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось подключиться к базе данных: " + e.getMessage());
            return;
        }

        primaryStage.setTitle("Библиотека - Управление книгами");

        // Запускаем музыку
        initializeMusic();

        // Создание гиф-фона
        StackPane root = createRootWithBackground();

        // Инициализация таблицы
        initTable();

        // Создание панелей
        HBox toolbar = createToolbar();
        HBox searchSortPanel = createSearchSortPanel();
        VBox form = createForm();

        // Создание основного контейнера (полностью прозрачного)
        VBox contentContainer = createContentContainer();
        contentContainer.getChildren().addAll(toolbar, searchSortPanel, table, form);

        root.getChildren().add(contentContainer);

        // Загрузка данных
        refreshTable();

        primaryStage.setScene(new Scene(root, 900, 650));

        // Останавливаем музыку при закрытии окна
        primaryStage.setOnCloseRequest(event -> {
            stopMusic();
        });

        primaryStage.show();
    }

    private void initializeMusic() {
        try {
            // Путь к вашему WAV файлу
            String musicPath = "C:\\Users\\user\\OneDrive\\Desktop\\Smeshariki_-_JOzhik_master_Phonk_77652172.wav";
            File musicFile = new File(musicPath);

            if (musicFile.exists()) {
                // Загружаем WAV файл
                AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(musicFile);
                audioClip = AudioSystem.getClip();
                audioClip.open(audioInputStream);

                // Настраиваем бесконечное повторение
                audioClip.loop(Clip.LOOP_CONTINUOUSLY);

                // Запускаем музыку
                audioClip.start();
                isMusicPlaying = true;
                System.out.println("Фоновая музыка запущена: " + musicPath);

            } else {
                System.out.println("Файл не найден: " + musicPath);
                // Создаем резервный звук если файл не найден
                createFallbackSound();
            }

        } catch (Exception e) {
            System.err.println("Ошибка при загрузке WAV: " + e.getMessage());
            createFallbackSound();
        }
    }

    private void createFallbackSound() {
        try {
            // Создаем простой резервный звук (бип)
            audioClip = AudioSystem.getClip();
            AudioFormat format = new AudioFormat(44100, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(Clip.class, format);

            if (!AudioSystem.isLineSupported(info)) {
                System.out.println("Резервный звук не поддерживается");
                return;
            }

            // Создаем простой тон
            int duration = 1000; // миллисекунды
            int frequency = 440; // Гц (нота Ля)

            byte[] buffer = new byte[44100 * duration / 1000];
            for (int i = 0; i < buffer.length; i++) {
                double angle = 2.0 * Math.PI * i * frequency / 44100;
                buffer[i] = (byte) (Math.sin(angle) * 127);
            }

            AudioInputStream ais = new AudioInputStream(
                    new java.io.ByteArrayInputStream(buffer),
                    new AudioFormat(44100, 8, 1, true, false),
                    buffer.length
            );

            audioClip.open(ais);
            audioClip.loop(Clip.LOOP_CONTINUOUSLY);
            audioClip.start();
            isMusicPlaying = true;
            System.out.println("Запущен резервный звук");

        } catch (Exception e) {
            System.err.println("Не удалось создать резервный звук: " + e.getMessage());
        }
    }

    private void stopMusic() {
        if (audioClip != null && audioClip.isRunning()) {
            audioClip.stop();
            audioClip.close();
            isMusicPlaying = false;
            System.out.println("Музыка остановлена");
        }
    }

    private void toggleMusic() {
        if (audioClip != null) {
            if (isMusicPlaying) {
                audioClip.stop();
                isMusicPlaying = false;
                showAlert("Музыка", "Музыка приостановлена");
            } else {
                audioClip.start();
                audioClip.loop(Clip.LOOP_CONTINUOUSLY);
                isMusicPlaying = true;
                showAlert("Музыка", "Музыка включена");
            }
        }
    }

    private StackPane createRootWithBackground() {
        StackPane root = new StackPane();

        try {
            // Создаем ImageView с новой гиф-изображением
            Image backgroundImage = new Image("file:C:/Users/user/OneDrive/Desktop/tumblr_aad10523dd7dcb24c8716649cb90e2d0_310db5b8_250.gif");
            ImageView backgroundImageView = new ImageView(backgroundImage);

            // Настраиваем размеры изображения
            backgroundImageView.setFitWidth(900);
            backgroundImageView.setFitHeight(650);
            backgroundImageView.setPreserveRatio(false);
            backgroundImageView.setOpacity(0.9); // Яркость

            // Добавляем ImageView как фон
            root.getChildren().add(backgroundImageView);

        } catch (Exception e) {
            System.out.println("Не удалось загрузить фоновое изображение: " + e.getMessage());
            root.setStyle("-fx-background-color: linear-gradient(to bottom, #ff6b6b, #4ecdc4);");
        }

        return root;
    }

    private VBox createContentContainer() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        // ПОЛНОСТЬЮ ПРОЗРАЧНЫЙ фон - убираем белый цвет
        container.setStyle("-fx-background-color: transparent;" +
                "-fx-border-color: rgba(255, 255, 255, 0.3);" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 10;");

        return container;
    }

    private void initTable() {
        table = new TableView<>();
        bookData = FXCollections.observableArrayList();
        table.setItems(bookData);

        // Полупрозрачный фон для таблицы для читаемости
        table.setStyle("-fx-background-color: rgba(255, 255, 255, 0.7);" +
                "-fx-border-color: rgba(255, 255, 255, 0.5);");

        TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8);");

        TableColumn<Book, String> titleCol = new TableColumn<>("Название");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8);");

        TableColumn<Book, String> authorCol = new TableColumn<>("Автор");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        authorCol.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8);");

        TableColumn<Book, Integer> yearCol = new TableColumn<>("Год");
        yearCol.setCellValueFactory(new PropertyValueFactory<>("year"));
        yearCol.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8);");

        TableColumn<Book, String> genreCol = new TableColumn<>("Жанр");
        genreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));
        genreCol.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8);");

        TableColumn<Book, Boolean> availableCol = new TableColumn<>("Доступна");
        availableCol.setCellValueFactory(new PropertyValueFactory<>("available"));
        availableCol.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8);");

        table.getColumns().addAll(idCol, titleCol, authorCol, yearCol, genreCol, availableCol);
    }

    private HBox createToolbar() {
        Button addButton = new Button("Добавить");
        addButton.setOnAction(e -> addBook());

        Button editButton = new Button("Редактировать");
        editButton.setOnAction(e -> editBook());

        Button deleteButton = new Button("Удалить");
        deleteButton.setOnAction(e -> deleteBook());

        Button viewButton = new Button("Просмотреть");
        viewButton.setOnAction(e -> viewSelectedBook());

        Button refreshButton = new Button("Обновить");
        refreshButton.setOnAction(e -> refreshTable());

        // Кнопка управления музыкой
        Button musicButton = new Button("🔊 Музыка");
        musicButton.setOnAction(e -> toggleMusic());

        HBox toolbar = new HBox(10, addButton, editButton, deleteButton, viewButton, refreshButton, musicButton);
        return toolbar;
    }

    private HBox createSearchSortPanel() {
        // Панель поиска
        searchField = new TextField();
        searchField.setPromptText("Введите название или автора...");

        Button exactSearchButton = new Button("Точный поиск");
        exactSearchButton.setOnAction(e -> searchBooks(true));

        Button fuzzySearchButton = new Button("Общий поиск");
        fuzzySearchButton.setOnAction(e -> searchBooks(false));

        HBox searchBox = new HBox(10, new Label("Поиск:"), searchField, exactSearchButton, fuzzySearchButton);

        // Панель сортировки
        sortComboBox = new ComboBox<>();
        sortComboBox.getItems().addAll("Название", "Автор", "Год", "Жанр");
        sortComboBox.setPromptText("Выберите поле...");

        Button sortButton = new Button("Сортировать");
        sortButton.setOnAction(e -> applySorting());

        HBox sortBox = new HBox(10, new Label("Сортировка:"), sortComboBox, sortButton);

        HBox mainPanel = new HBox(20, searchBox, sortBox);
        return mainPanel;
    }

    private VBox createForm() {
        titleField = new TextField();
        titleField.setPromptText("Название книги");

        authorField = new TextField();
        authorField.setPromptText("Автор");

        yearField = new TextField();
        yearField.setPromptText("Год издания");

        genreField = new TextField();
        genreField.setPromptText("Жанр");

        availableCheckBox = new CheckBox("Доступна для выдачи");
        availableCheckBox.setSelected(true);

        Button saveButton = new Button("Сохранить");
        saveButton.setOnAction(e -> saveBook());

        Button clearButton = new Button("Очистить");
        clearButton.setOnAction(e -> clearForm());

        HBox buttonBox = new HBox(10, saveButton, clearButton);

        VBox form = new VBox(10,
                new Label("Добавить/Редактировать книгу:"),
                titleField, authorField, yearField, genreField, availableCheckBox, buttonBox
        );
        form.setPadding(new Insets(10));
        // Полупрозрачный фон для формы
        form.setStyle("-fx-background-color: rgba(255, 255, 255, 0.7);" +
                "-fx-border-color: rgba(255, 255, 255, 0.5);" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 5;");

        return form;
    }

    // --- Остальная бизнес-логика без изменений ---
    // (refreshTable, addBook, editBook, deleteBook, viewSelectedBook,
    // searchBooks, applySorting, convertSortFieldToEnglish, saveBook,
    // clearForm, getBookFromForm, validateForm, showAlert)

    private void refreshTable() {
        try {
            List<Book> books = dbHandler.getAllBooks();
            bookData.clear();
            bookData.addAll(books);
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось загрузить данные: " + e.getMessage());
        }
    }

    private void addBook() {
        try {
            if (validateForm()) {
                Book book = getBookFromForm(0);
                dbHandler.addBook(book);
                refreshTable();
                clearForm();
                showAlert("Успех", "Книга успешно добавлена!");
            }
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось добавить книгу: " + e.getMessage());
        }
    }

    private void editBook() {
        Book selectedBook = table.getSelectionModel().getSelectedItem();
        if (selectedBook != null) {
            try {
                if (validateForm()) {
                    Book updatedBook = getBookFromForm(selectedBook.getId());
                    dbHandler.updateBook(updatedBook);
                    refreshTable();
                    clearForm();
                    showAlert("Успех", "Книга успешно обновлена!");
                }
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось обновить книгу: " + e.getMessage());
            }
        } else {
            showAlert("Предупреждение", "Выберите книгу для редактирования.");
        }
    }

    private void deleteBook() {
        Book selectedBook = table.getSelectionModel().getSelectedItem();
        if (selectedBook != null) {
            try {
                dbHandler.deleteBook(selectedBook.getId());
                refreshTable();
                clearForm();
                showAlert("Успех", "Книга успешно удалена!");
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось удалить книгу: " + e.getMessage());
            }
        } else {
            showAlert("Предупреждение", "Выберите книгу для удаления.");
        }
    }

    private void viewSelectedBook() {
        Book selectedBook = table.getSelectionModel().getSelectedItem();
        if (selectedBook != null) {
            titleField.setText(selectedBook.getTitle());
            authorField.setText(selectedBook.getAuthor());
            yearField.setText(String.valueOf(selectedBook.getYear()));
            genreField.setText(selectedBook.getGenre());
            availableCheckBox.setSelected(selectedBook.isAvailable());
        } else {
            showAlert("Предупреждение", "Выберите книгу для просмотра.");
        }
    }

    private void searchBooks(boolean exactMatch) {
        String searchTerm = searchField.getText().trim();
        if (!searchTerm.isEmpty()) {
            try {
                List<Book> books = dbHandler.searchBooks(searchTerm, exactMatch);
                bookData.clear();
                bookData.addAll(books);
                if (books.isEmpty()) {
                    showAlert("Информация", "Книги по вашему запросу не найдены.");
                }
            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка при поиске: " + e.getMessage());
            }
        } else {
            refreshTable();
        }
    }

    private void applySorting() {
        String sortByRussian = sortComboBox.getValue();
        if (sortByRussian != null && !sortByRussian.isEmpty()) {
            try {
                String sortByEnglish = convertSortFieldToEnglish(sortByRussian);
                List<Book> books = dbHandler.getSortedBooks(sortByEnglish);
                bookData.clear();
                bookData.addAll(books);
            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка при сортировке: " + e.getMessage());
            }
        } else {
            showAlert("Предупреждение", "Выберите поле для сортировки.");
        }
    }

    private String convertSortFieldToEnglish(String russianField) {
        switch (russianField) {
            case "Название": return "title";
            case "Автор": return "author";
            case "Год": return "year";
            case "Жанр": return "genre";
            default: return "title";
        }
    }

    private void saveBook() {
        addBook();
    }

    private void clearForm() {
        titleField.clear();
        authorField.clear();
        yearField.clear();
        genreField.clear();
        availableCheckBox.setSelected(true);
    }

    private Book getBookFromForm(int id) {
        String title = titleField.getText();
        String author = authorField.getText();
        int year = Integer.parseInt(yearField.getText());
        String genre = genreField.getText();
        boolean available = availableCheckBox.isSelected();

        return new Book(id, title, author, year, genre, available);
    }

    private boolean validateForm() {
        if (titleField.getText().trim().isEmpty()) {
            showAlert("Ошибка", "Введите название книги");
            return false;
        }
        if (authorField.getText().trim().isEmpty()) {
            showAlert("Ошибка", "Введите автора книги");
            return false;
        }
        try {
            Integer.parseInt(yearField.getText());
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Год должен быть числом");
            return false;
        }
        return true;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}