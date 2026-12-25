# SpringMVCDemo — Student REST API

Create students, look them up by ID, and list all students through a Spring MVC REST API. The project shows how to start embedded Tomcat from Java, register Spring’s `DispatcherServlet`, and handle JSON requests.

Student records live in memory. **Restarting the application clears all records** and resets the ID counter. No database or separate Tomcat installation is required.

## Run in IntelliJ IDEA

1. Install JDK 23 and clone the repository.

   ```sh
   git clone https://github.com/nikhil17262003/SpringMVCDemo.git
   cd SpringMVCDemo
   ```

2. Open the folder containing [pom.xml](pom.xml) in IntelliJ IDEA. Select JDK 23 as the project SDK and let Maven load the dependencies.
3. Run the `main` method in [Main.java](src/main/java/org/Nikhil/Main.java). Keep the project root as the working directory.
4. When the console prints `Tomcat started on port 8080`, open [http://localhost:8080/students](http://localhost:8080/students). A fresh instance returns an empty JSON array, `[]`.

If port 8080 is busy, stop the other server or change `tomcat.setPort(8080)` in `Main.java`. Use the new port in the URLs below.

## Try it in Postman

### 1. Create a student

Send a **POST** request to `http://localhost:8080/students`. Choose **Body → raw → JSON** and enter the following data.

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com"
}
```

The first request after startup should return **201 Created** with the saved student.

```json
{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.com"
}
```

Omit `id` when creating a student so the repository generates one. Supplying an existing ID replaces the record stored under that ID.

### 2. Retrieve the student

Send **GET** to `http://localhost:8080/students/1`. Use the ID returned by your POST request if it differs from `1`. A successful lookup returns **200 OK** and the student object. An unknown ID returns **404 Not Found** with an empty body.

### 3. List all students

Send **GET** to `http://localhost:8080/students`. The response is a JSON array. Create a second student and repeat the request to see both records. Their order can vary.

## API reference

| Method | Path | Result |
| --- | --- | --- |
| POST | `/students` | 201 · Saved student |
| GET | `/students/{id}` | 200 · Student, or 404 if the ID is missing from storage |
| GET | `/students` | 200 · Array of students, including `[]` when empty |

## How a request works

[Main.java](src/main/java/org/Nikhil/Main.java) starts Tomcat and registers the dispatcher servlet. [WebConfig.java](src/main/java/org/Nikhil/Config/WebConfig.java) enables Spring MVC and scans `org.Nikhil` for components.

For a request such as `GET /students/1`, Spring MVC passes the ID through three layers.

1. [StudentController](src/main/java/org/Nikhil/Controller/StudentController.java) reads the ID from the URL and calls the service.
2. [StudentService](src/main/java/org/Nikhil/StudentService/StudentService.java) asks the repository for the student.
3. [StudentRepository](src/main/java/org/Nikhil/Repository/StudentRepository.java) looks up the ID in a `ConcurrentHashMap`. The controller uses the result to choose the HTTP status, and Jackson converts a matching [Student](src/main/java/org/Nikhil/Entity/Student.java) into JSON.

## Technology

The [Maven configuration](pom.xml) targets Java 23 and declares Spring Web MVC 7.0.7, embedded Apache Tomcat 11.0.23, and Jackson Databind 3.3.0.
