package org.gfg.JBDL98_JPA.repository;

import org.gfg.JBDL98_JPA.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository // it's for the database interaction
public interface StudentRepository extends JpaRepository<Student,Integer> {

    Student findByName(String name);

    Student findByEmail(String email);

    Student findByNameAndEmail(String name, String email);

    List<Student> findDistinctByEmail(String email);


    List<Student> findByNameOrEmail(String name, String email);


    List<Student> findByNameStartingWith(String name);


    @Query("from student s where s.name=?1")
    List<Student> findByNameQuery(String name);

    @Query("from student s where s.name=?1 and s.email=?2")
    Student findByNameEmailQuery(String name,String email);

    @Query("update student s set s.email=:email where s.id=:id")
    @Modifying
    @Transactional
    int updateEmail(String email, int id);


//    @Query(nativeQuery = true)
//    Student findByNativeQuery();


}
