package org.gfg.SplitWiseApp.Expense.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.User.model.User;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity(name = "expenses")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    String description;

    @Column(precision = 10, scale = 2)
    BigDecimal amount;

    @ManyToOne
    @JoinColumn(name = "group_id", referencedColumnName = "id")
    Group group;

    @ManyToOne
    @JoinColumn(name = "paid_by", referencedColumnName = "id")
    User paidBy;

    @Enumerated(EnumType.STRING)
    SplitType splitType;

    @CreationTimestamp
    Date createdAt;


    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL)
    List<ExpenseSplit> expenseSplits = new ArrayList<>();


}
