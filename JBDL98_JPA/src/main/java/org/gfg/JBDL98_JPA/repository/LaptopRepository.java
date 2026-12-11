package org.gfg.JBDL98_JPA.repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import org.gfg.JBDL98_JPA.model.Laptop;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LaptopRepository extends JpaRepository<Laptop, Integer> {


}
