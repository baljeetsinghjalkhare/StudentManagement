package com.student.controller;

import com.student.dto.ApiResponse;
import com.student.dto.LoginRequest;
import com.student.dto.RegisterRequest;
import com.student.entity.Student;
import com.student.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

import static org.springframework.http.ResponseEntity.*;


// @RestController = @Controller + @ResponseBody on every method
// Meaning: every method returns DATA (JSON), not a view name

@RestController   // NOT @RestController — this returns view names (HTML pages)
@RequestMapping("/api") // every URL in this class starts with /api
public class StudentController {

    // Spring injects the repository — you don't create it with "new"
    @Autowired
    private StudentRepository studentRepository;


    // ═══════════════════════════════════════════════
    //  POST /api/register
    //  Body: { "name":"Rahul", "email":"r@g.com", "password":"1234" }
    // ═══════════════════════════════════════════════
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody RegisterRequest registerRequest) {
        //                                     ↑
        // @RequestBody: Spring reads the JSON body and
        // fills it into RegisterRequest object automatically

        // 1. Check if email already exists in DB
        if (studentRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)             // HTTP 409
                    .body(new ApiResponse(false, "Email already registered! "));
        }

        // 2. Build Student entity from the DTO
        Student student = new Student();
        student.setName(registerRequest.getName());
        student.setEmail(registerRequest.getEmail());
        student.setPassword(registerRequest.getPassword());   // plain text for now — Step 5 adds BCrypt
        student.setRole("USER");    // default role for every new student

        // 3. Save to database
        Student saved = studentRepository.save(student);

        // 4. NEVER return the password in a response
        saved.setPassword(null);

        return ResponseEntity
                .status(HttpStatus.CREATED)             // HTTP 201
                .body(new ApiResponse(true, "Registered successfully!"));
    }


    // ═══════════════════════════════════════════════
    //  POST /api/login
    //  Body: { "email":"r@g.com", "password":"1234" }
    // ═══════════════════════════════════════════════
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest loginRequest) {
        // 1. Does this email exist?
        Optional<Student> optional = studentRepository.findByEmail(loginRequest.getEmail());
        if (optional.isEmpty()) {
            return status(HttpStatus.NOT_FOUND)   //HTTP 404
                    .body(new ApiResponse(false, "Invalid email or password! try again "));
        }

        Student student = optional.get();


        //  2. Does password match?
        if (!student.getPassword().equals(loginRequest.getPassword())) {
            return status(HttpStatus.UNAUTHORIZED)   // HTTP 401
                    .body(new ApiResponse(false, "Wrong Password!"));
        }

        // 3. Login Success
        student.setPassword(null);  // never send password back

        return ok(new ApiResponse(true, "Login successful!", student));
        //       ↑ .ok() =   HTTP 200

    }


    // ═══════════════════════════════════════════════
    //  GET /api/students
    //  Returns all students
    // ═══════════════════════════════════════════════

    @GetMapping("/students")
    public ResponseEntity<ApiResponse> getAllStudents() {

        List<Student> students=studentRepository.findAll();


        // Hide passwords from every student before sending

        students.forEach(student->student.setPassword(null));

        return ResponseEntity
                .ok(new ApiResponse(true, "Students fetched successfully!", students));
    }

    // ═══════════════════════════════════════════════
    //  GET /api/students/{id}
    //  Returns one student by their ID
    // ═══════════════════════════════════════════════

    @GetMapping("students/{id}")
    public ResponseEntity<ApiResponse> getStudentById(@PathVariable Long id) {

        //                                              ↑
        // @PathVariable: grabs the {id} from the URL
        // e.g. /api/students/3 → id = 3

        Optional<Student> optional = studentRepository.findById(id);

        if(optional.isEmpty()){
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)  //HTTP 404
                    .body(new ApiResponse(false, "Student id not found!"));

        }

        Student student = optional.get();
        student.setPassword(null);

        return ResponseEntity
                .ok(new ApiResponse(true, "Student fetched successfully!", student)); //HTTP 200

    }


    // ═══════════════════════════════════════════════
    //  PUT /api/students/{id}
    //  Updates an existing student
    //  Body: { "name":"New Name", "email":"new@g.com" }
    // ═══════════════════════════════════════════════

    @PutMapping("/students/{id}")
    public ResponseEntity<ApiResponse> updateStudent(@PathVariable Long id,
                                                     @RequestBody RegisterRequest registerRequest){

        Optional<Student> optional = studentRepository.findById(id);
        if(optional.isEmpty()){
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)    //HTTP 404
                    .body(new ApiResponse(false, "Student id not found!"));
        }
        Student student = optional.get();
        student.setName(registerRequest.getName());
        student.setEmail(registerRequest.getEmail());
        student.setRole(registerRequest.getRole());

        // Only update password if a new one was actually sent
        if(registerRequest.getPassword() != null && !registerRequest.getPassword().isEmpty()){
            student.setPassword(registerRequest.getPassword());
        }
      Student updated=studentRepository.save(student);

        updated.setPassword(null);

        return ResponseEntity
                .ok(new ApiResponse(true, "Student updated successfully!", updated));

    }

    // ═══════════════════════════════════════════════
    //  DELETE /api/students/{id}
    //  Deletes a student by ID
    // ═══════════════════════════════════════════════

    @DeleteMapping("/students/{id}")
    public ResponseEntity<ApiResponse> deleteStudent(@PathVariable Long id){
        if(!studentRepository.existsById(id)) {  // existsById() return boolean
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)   //HTTP 404
                    .body(new ApiResponse(false, "Student id not found!"));
        }

        studentRepository.deleteById(id);

        return ResponseEntity
                .ok(new ApiResponse(true, "Student deleted successfully!"));

    }
}



/*
    // ──────────────────────────────────────────────
    // HOME
    // ──────────────────────────────────────────────

    @GetMapping("/")
    public String home() {
        return "redirect:/login";   // visiting "/" goes straight to login
    }


    // ──────────────────────────────────────────────
    // REGISTER
    // ──────────────────────────────────────────────


    //show register form
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("student",new Student());// empty object for the form to bind to
        return "register";   // loads templates/register.html
    }


    // Handle the register form submission
    @PostMapping("/register")
    public String registerStudent(@ModelAttribute Student student, Model model) {
        // Check if email is already taken
        if(studentRepository.findByEmail(student.getEmail()).isPresent()){
            model.addAttribute("error","This email already exists! please login again");
       return  "register"; // stay on register page, show erro
        }
        // Save to DB — password stored plain text for now
        studentRepository.save(student);

        // Redirect to login with a success message
        return "redirect:/login?registered=true";
    }

    // ──────────────────────────────────────────────
    // LOGIN
    // ──────────────────────────────────────────────

    // Show the login form
    @GetMapping("/login")
    public String showLoginForm(@RequestParam(required = false) String registered,  // ?registered=true
                                @RequestParam(required = false) String logout,      // ?logout=true
                                Model model) {

        if("true".equals(registered)){
            model.addAttribute("success","registraion successful! please login ");
        }

        if("true".equals(logout)){
            model.addAttribute("success","logout successful! please login ");
        }

        return "login";  // loads templates/login.html

    }


    //Handle the login Form submission
    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session, // session = server-side storage for this user's visit
                        Model model) {
        Optional<Student> optionalStudent = studentRepository.findByEmail(email);

        // Email not found → redirect to register
        if(optionalStudent.isEmpty())
        {
            model.addAttribute("error","Invalid email or password! Please register first. ");
            model.addAttribute("showRegisterForm",true);
            return "login";

        }
        Student student = optionalStudent.get();

        //password doest not matchh

        if(!student.getPassword().equals(password))
        {
            model.addAttribute("error","wrong password! try again. ");

            return "login";
        }

        // Login success — store student in session
        // This is the manual version of what Spring Security does automatically

        session.setAttribute("loggedInStudent", student);

        return "redirect:/dashboard";
    }



    // ──────────────────────────────────────────────
    // DASHBOARD — shows all students (protected)
    // ──────────────────────────────────────────────


    @GetMapping("/dashboard")
    public String Dashboard(HttpSession session, Model model) {

        // Guard: if not logged in, send back to login
        Student loggedIn =(Student) session.getAttribute("loggedInStudent");
        if(loggedIn==null)
        {
            return "redirect:/login";
        }

        List<Student> students= studentRepository.findAll();
        model.addAttribute("students",students);
        model.addAttribute("loggedInStudent",loggedIn);

        return "dashboard";
    }

    // ──────────────────────────────────────────────
    // ADD STUDENT (from dashboard form)
    // ──────────────────────────────────────────────

    @PostMapping("/students/add")
    public String addStudent(@ModelAttribute Student student, HttpSession session) {
        if(session.getAttribute("loggedInStudent")==null)
        {
            return "redirect:/login";
        }

        studentRepository.save(student);
        return "redirect:/dashboard";
    }


    // ──────────────────────────────────────────────
    // EDIT STUDENT — show pre-filled form
    // ──────────────────────────────────────────────

    @GetMapping("/students/edit/{id}")
    public String showEditForm(@PathVariable Long id,
                               HttpSession session,
                               Model model) {
        if(session.getAttribute("loggedInStudent")==null)
        {
            return "redirect:/login";
        }

        Optional<Student> optionalStudent = studentRepository.findById(id);
        if(optionalStudent.isEmpty())
        {
            return "redirect:/login";
        }

        model.addAttribute("student",optionalStudent.get());
        return "edit";
    }


    // ──────────────────────────────────────────────
    // UPDATE STUDENT — process the edit form
    // ──────────────────────────────────────────────


    @PostMapping("/students/update/{id}")
    public String updateStudent(@PathVariable Long id,
                                @ModelAttribute Student updatedStudent,
                                HttpSession session) {
        if(session.getAttribute("loggedInStudent")==null)
        {
            return "redirect:/login";
        }

        Optional<Student> optionalStudent = studentRepository.findById(id);

        if(optionalStudent.isPresent())
        {
            Student exixting=optionalStudent.get();
            exixting.setName(updatedStudent.getName());
            exixting.setEmail(updatedStudent.getEmail());

            // Only update password if a new one was typed

            if(updatedStudent.getPassword()!=null && !updatedStudent.getPassword().isEmpty()){
                exixting.setPassword(updatedStudent.getPassword());
            }
            studentRepository.save(exixting);
        }
        return "redirect:/dashboard";
    }


    // ──────────────────────────────────────────────
    // DELETE STUDENT
    // ──────────────────────────────────────────────

    @GetMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id, HttpSession session) {

        if (session.getAttribute("loggedInStudent") == null) {
            return "redirect:/login";
        }

        studentRepository.deleteById(id);
        return "redirect:/dashboard";
    }



    // ──────────────────────────────────────────────
    // LOGOUT
    // ──────────────────────────────────────────────

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }


}


 */