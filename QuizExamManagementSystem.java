import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuizExamManagementSystem extends Application {
    private static final String QUESTION_FILE = "questions.txt";
    private static final String EXAM_FILE = "exams.txt";
    private static final String RESULT_FILE = "results.txt";

    private final ObservableList<Question> questions = FXCollections.observableArrayList();
    private final ObservableList<Exam> exams = FXCollections.observableArrayList();
    private final ObservableList<String> results = FXCollections.observableArrayList();

    private TableView<Question> questionTable;
    private TableView<Exam> examTable;
    private ListView<String> resultList;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        loadQuestions();
        loadExams();
        loadResults();

        TabPane tabs = new TabPane();
        tabs.getTabs().add(createQuestionTab());
        tabs.getTabs().add(createQuizTab());
        tabs.getTabs().add(createExamTab());
        tabs.getTabs().add(createResultsTab());

        Label heading = new Label("QUIZ & EXAM MANAGEMENT SYSTEM");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #17365D;");
        VBox root = new VBox(12, heading, tabs);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #F4F7FB;");

        stage.setTitle("Quiz and Exam Management System");
        stage.setScene(new Scene(root, 1000, 650));
        stage.setMinWidth(850);
        stage.setMinHeight(550);
        stage.setOnCloseRequest(event -> saveAll());
        stage.show();
    }

    private Tab createQuestionTab() {
        questionTable = new TableView<>(questions);
        TableColumn<Question, String> qCol = new TableColumn<>("Question");
        qCol.setCellValueFactory(new PropertyValueFactory<>("questionText"));
        qCol.setPrefWidth(340);

        TableColumn<Question, String> aCol = new TableColumn<>("Option A");
        aCol.setCellValueFactory(new PropertyValueFactory<>("optionA"));
        aCol.setPrefWidth(130);

        TableColumn<Question, String> bCol = new TableColumn<>("Option B");
        bCol.setCellValueFactory(new PropertyValueFactory<>("optionB"));
        bCol.setPrefWidth(130);

        TableColumn<Question, String> cCol = new TableColumn<>("Option C");
        cCol.setCellValueFactory(new PropertyValueFactory<>("optionC"));
        cCol.setPrefWidth(130);

        TableColumn<Question, String> dCol = new TableColumn<>("Option D");
        dCol.setCellValueFactory(new PropertyValueFactory<>("optionD"));
        dCol.setPrefWidth(130);

        TableColumn<Question, String> answerCol = new TableColumn<>("Answer");
        answerCol.setCellValueFactory(new PropertyValueFactory<>("correctAnswer"));
        answerCol.setPrefWidth(80);
        questionTable.getColumns().addAll(qCol, aCol, bCol, cCol, dCol, answerCol);

        TextField questionField = new TextField();
        questionField.setPromptText("Enter question");
        TextField aField = new TextField();
        aField.setPromptText("Option A");
        TextField bField = new TextField();
        bField.setPromptText("Option B");
        TextField cField = new TextField();
        cField.setPromptText("Option C");
        TextField dField = new TextField();
        dField.setPromptText("Option D");
        ComboBox<String> answerBox = new ComboBox<>();
        answerBox.getItems().addAll("A", "B", "C", "D");
        answerBox.setPromptText("Correct answer");

        Button addButton = new Button("Add Question");
        addButton.setOnAction(e -> {
            if (questionField.getText().isBlank() || aField.getText().isBlank()
                    || bField.getText().isBlank() || cField.getText().isBlank()
                    || dField.getText().isBlank() || answerBox.getValue() == null) {
                showAlert(Alert.AlertType.WARNING, "Please enter the question, all four options, and the correct answer.");
                return;
            }
            questions.add(new Question(questionField.getText().trim(), aField.getText().trim(),
                    bField.getText().trim(), cField.getText().trim(), dField.getText().trim(),
                    answerBox.getValue()));
            saveQuestions();
            questionField.clear();
            aField.clear(); bField.clear(); cField.clear(); dField.clear();
            answerBox.setValue(null);
        });

        Button deleteButton = new Button("Delete Selected");
        deleteButton.setOnAction(e -> {
            Question selected = questionTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.INFORMATION, "Select a question to delete.");
                return;
            }
            questions.remove(selected);
            saveQuestions();
        });

        VBox form = new VBox(8,
                questionField,
                new HBox(8, aField, bField),
                new HBox(8, cField, dField),
                new HBox(10, answerBox, addButton, deleteButton));
        form.setPadding(new Insets(10));
        return new Tab("Question Bank", new VBox(10, questionTable, form));
    }

    private Tab createQuizTab() {
        Label info = new Label("Start a quiz using the questions saved in the Question Bank.");
        info.setStyle("-fx-font-size: 14px;");
        Button startButton = new Button("Start Quiz");
        startButton.setStyle("-fx-font-size: 15px; -fx-padding: 10 25 10 25;");
        Label countLabel = new Label();
        countLabel.textProperty().bind(javafx.beans.binding.Bindings.size(questions).asString("Available questions: %d"));

        startButton.setOnAction(e -> startQuiz());
        VBox box = new VBox(20, info, countLabel, startButton);
        box.setPadding(new Insets(30));
        box.setAlignment(javafx.geometry.Pos.TOP_CENTER);
        return new Tab("Take Quiz", box);
    }

    private void startQuiz() {
        if (questions.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Add questions in the Question Bank before starting a quiz.");
            return;
        }

        int score = 0;
        int number = 0;
        for (Question q : new ArrayList<>(questions)) {
            number++;
            ChoiceDialog<String> dialog = new ChoiceDialog<>("A",
                    "A", "B", "C", "D");
            dialog.setTitle("Quiz Question " + number);
            dialog.setHeaderText("Question " + number + " of " + questions.size());
            dialog.setContentText(q.getQuestionText() + "\n\nA. " + q.getOptionA()
                    + "\nB. " + q.getOptionB() + "\nC. " + q.getOptionC()
                    + "\nD. " + q.getOptionD() + "\n\nChoose your answer:");
            Optional<String> selected = dialog.showAndWait();
            if (selected.isEmpty()) {
                showAlert(Alert.AlertType.INFORMATION, "Quiz cancelled. No result was recorded.");
                return;
            }
            if (selected.get().equals(q.getCorrectAnswer())) {
                score++;
            }
        }

        String summary = "Quiz completed. Score: " + score + " / " + questions.size()
                + " (" + String.format("%.1f", score * 100.0 / questions.size()) + "%)";
        results.add(LocalDate.now() + " - " + summary);
        saveResults();
        showAlert(Alert.AlertType.INFORMATION, summary);
    }

    private Tab createExamTab() {
        examTable = new TableView<>(exams);
        TableColumn<Exam, String> nameCol = new TableColumn<>("Exam Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("examName"));
        nameCol.setPrefWidth(300);
        TableColumn<Exam, String> subjectCol = new TableColumn<>("Subject");
        subjectCol.setCellValueFactory(new PropertyValueFactory<>("subject"));
        subjectCol.setPrefWidth(220);
        TableColumn<Exam, LocalDate> dateCol = new TableColumn<>("Exam Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("examDate"));
        dateCol.setPrefWidth(160);
        TableColumn<Exam, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("examTime"));
        timeCol.setPrefWidth(150);
        examTable.getColumns().addAll(nameCol, subjectCol, dateCol, timeCol);

        TextField nameField = new TextField();
        nameField.setPromptText("Exam name");
        TextField subjectField = new TextField();
        subjectField.setPromptText("Subject");
        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Exam date");
        TextField timeField = new TextField();
        timeField.setPromptText("Time (e.g. 10:00 AM)");

        Button addButton = new Button("Add Exam");
        addButton.setOnAction(e -> {
            if (nameField.getText().isBlank() || subjectField.getText().isBlank()
                    || datePicker.getValue() == null || timeField.getText().isBlank()) {
                showAlert(Alert.AlertType.WARNING, "Enter exam name, subject, date, and time.");
                return;
            }
            exams.add(new Exam(nameField.getText().trim(), subjectField.getText().trim(),
                    datePicker.getValue(), timeField.getText().trim()));
            saveExams();
            nameField.clear(); subjectField.clear(); datePicker.setValue(null); timeField.clear();
        });

        Button deleteButton = new Button("Delete Selected");
        deleteButton.setOnAction(e -> {
            Exam selected = examTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.INFORMATION, "Select an exam to delete.");
                return;
            }
            exams.remove(selected);
            saveExams();
        });

        VBox form = new VBox(8, new HBox(8, nameField, subjectField),
                new HBox(8, datePicker, timeField, addButton, deleteButton));
        form.setPadding(new Insets(10));
        return new Tab("Exam Schedule", new VBox(10, examTable, form));
    }

    private Tab createResultsTab() {
        resultList = new ListView<>(results);
        Button refresh = new Button("Refresh Results");
        refresh.setOnAction(e -> loadResults());
        VBox box = new VBox(10, new Label("Previously completed quiz results:"), resultList, refresh);
        box.setPadding(new Insets(15));
        return new Tab("Results", box);
    }

    private void loadQuestions() {
        File file = new File(QUESTION_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                if (p.length == 6) {
                    questions.add(new Question(p[0], p[1], p[2], p[3], p[4], p[5]));
                }
            }
        } catch (IOException ex) {
            showAlert(Alert.AlertType.ERROR, "Could not load questions: " + ex.getMessage());
        }
    }

    private void saveQuestions() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(QUESTION_FILE))) {
            for (Question q : questions) {
                writer.println(clean(q.getQuestionText()) + "|" + clean(q.getOptionA()) + "|"
                        + clean(q.getOptionB()) + "|" + clean(q.getOptionC()) + "|"
                        + clean(q.getOptionD()) + "|" + q.getCorrectAnswer());
            }
        } catch (IOException ex) {
            showAlert(Alert.AlertType.ERROR, "Could not save questions: " + ex.getMessage());
        }
    }

    private void loadExams() {
        File file = new File(EXAM_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                if (p.length == 4) {
                    exams.add(new Exam(p[0], p[1], LocalDate.parse(p[2]), p[3]));
                }
            }
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Could not load exams: " + ex.getMessage());
        }
    }

    private void saveExams() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(EXAM_FILE))) {
            for (Exam exam : exams) {
                writer.println(clean(exam.getExamName()) + "|" + clean(exam.getSubject()) + "|"
                        + exam.getExamDate() + "|" + clean(exam.getExamTime()));
            }
        } catch (IOException ex) {
            showAlert(Alert.AlertType.ERROR, "Could not save exams: " + ex.getMessage());
        }
    }

    private void loadResults() {
        results.clear();
        File file = new File(RESULT_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) results.add(line);
        } catch (IOException ex) {
            showAlert(Alert.AlertType.ERROR, "Could not load results: " + ex.getMessage());
        }
    }

    private void saveResults() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(RESULT_FILE))) {
            for (String result : results) writer.println(result);
        } catch (IOException ex) {
            showAlert(Alert.AlertType.ERROR, "Could not save results: " + ex.getMessage());
        }
    }

    private void saveAll() {
        saveQuestions();
        saveExams();
        saveResults();
    }

    private String clean(String value) {
        return value.replace("|", "/").replace("\n", " ");
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class Question {
        private final String questionText;
        private final String optionA;
        private final String optionB;
        private final String optionC;
        private final String optionD;
        private final String correctAnswer;

        public Question(String questionText, String optionA, String optionB,
                        String optionC, String optionD, String correctAnswer) {
            this.questionText = questionText;
            this.optionA = optionA;
            this.optionB = optionB;
            this.optionC = optionC;
            this.optionD = optionD;
            this.optionE = "";
            this.correctAnswer = correctAnswer;
        }
        private final String optionE;
        public String getQuestionText() { return questionText; }
        public String getOptionA() { return optionA; }
        public String getOptionB() { return optionB; }
        public String getOptionC() { return optionC; }
        public String getOptionD() { return optionD; }
        public String getCorrectAnswer() { return correctAnswer; }
    }

    public static class Exam {
        private final String examName;
        private final String subject;
        private final LocalDate examDate;
        private final String examTime;

        public Exam(String examName, String subject, LocalDate examDate, String examTime) {
            this.examName = examName;
            this.subject = subject;
            this.examDate = examDate;
            this.examTime = examTime;
        }
        public String getExamName() { return examName; }
        public String getSubject() { return subject; }
        public LocalDate getExamDate() { return examDate; }
        public String getExamTime() { return examTime; }
    }
}
