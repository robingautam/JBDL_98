package org.gfg.JBDL98_JDBC.service;

import org.gfg.JBDL98_JDBC.model.Student;
import org.gfg.JBDL98_JDBC.repository.StudentRepository;
import org.gfg.JBDL98_JDBC.request.StudentCreationRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    @Autowired
    StudentRepository studentRepository;

    public int createStudent(StudentCreationRequest studentCreationRequest){

        Student student = new Student();
        student.setName(studentCreationRequest.getName());
        student.setEmail(studentCreationRequest.getEmail());

        // Now we have this student object ready to persist in the database

       return studentRepository.persistData(student);

    }

    public Student getStudentById(int id){
       return studentRepository.findById(id);
    }


    public int updateStudent(int studentId,StudentCreationRequest studentCreationRequest){

        Student student = new Student();
        student.setName(studentCreationRequest.getName());
        student.setEmail(studentCreationRequest.getEmail());

        return studentRepository.updateStudent(studentId,student);
    }

    public int deleteStudent(int id){
        return studentRepository.deleteById(id);
    }
}
