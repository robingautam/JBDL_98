package org.gfg.JBDL98_JDBC.controller;


import org.gfg.JBDL98_JDBC.model.Student;
import org.gfg.JBDL98_JDBC.request.StudentCreationRequest;
import org.gfg.JBDL98_JDBC.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class StudentController {


    @Autowired
    StudentService studentService;

    @PostMapping("/create/student")
    public ResponseEntity createStudent( @RequestBody
            StudentCreationRequest studentCreationRequest){

        if (studentCreationRequest == null){
            return new ResponseEntity(HttpStatus.BAD_REQUEST);
        }

        // call the service class method to persist the student data

       int result = studentService.createStudent(studentCreationRequest);

        if (result>0){
            return new ResponseEntity("SUCCESS",HttpStatus.CREATED);
        }
        return new ResponseEntity("FAILED",HttpStatus.OK);
    }

    @GetMapping("/get/student/{id}")
    public ResponseEntity getStudentById(@PathVariable("id") String id){
        Student student = new Student();
        try {
            int studentId = Integer.parseInt(id);
           student = studentService.getStudentById(studentId);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity(student,HttpStatus.OK);
    }

    @PostMapping("/update/student/{id}")
    public ResponseEntity updateStudent(@RequestBody StudentCreationRequest studentCreationRequest,
                                        @PathVariable("id") String id){

        try {
            int studentId = Integer.parseInt(id);
            int result = studentService.updateStudent(studentId,studentCreationRequest);
            if (result>0){
                return new ResponseEntity<>(HttpStatus.OK);
            }
            return new ResponseEntity(HttpStatus.NOT_ACCEPTABLE);
        }
        catch (Exception e){
            System.out.println(e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }

    @PostMapping("/delete/student/{id}")
    public ResponseEntity deleteStudent(@PathVariable("id") String id){

        try {
            int studentId = Integer.parseInt(id);
            int result = studentService.deleteStudent(studentId);
            if (result>0){
                return new ResponseEntity<>(HttpStatus.OK);
            }
            return new ResponseEntity(HttpStatus.NOT_ACCEPTABLE);
        }
        catch (Exception e){
            System.out.println(e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }



}
