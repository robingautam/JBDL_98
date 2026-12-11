package org.gfg.JBDL98_JDBC.repository;

import org.gfg.JBDL98_JDBC.model.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class StudentRepository {

    @Autowired
    JdbcTemplate jdbcTemplate;

    public int persistData(Student student){
        int result = jdbcTemplate.update("INSERT INTO student (name, email) values (?,?)",student.getName(),student.getEmail());

        System.out.println("Rows Updated: "+result);

        return  result;
    }

    public Student findById(int id){

      Student student =  jdbcTemplate.queryForObject("select * from student where id = " + id, new RowMapper<Student>() {

            @Override
            public Student mapRow(ResultSet rs, int rowNum) throws SQLException {
              Student student = new Student();
              student.setId(rs.getInt("id"));
              student.setName(rs.getString("name"));
              student.setEmail(rs.getString("email"));
               return student;
            }
        });

      return student;
    }

    public int updateStudent(int studentId, Student student){
      return  jdbcTemplate.update("update student set email = ? where id = ?",student.getEmail(),studentId);
    }


    public int deleteById(int id){
       return jdbcTemplate.update("delete from student where id = "+id);
    }
}
