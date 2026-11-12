package demo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;


    @Entity
    @Table(name = "demo")
    public class DemoEntity {
        @Id
        @Column(name = "id")
        private Integer id;

        @Column(name = "termin_id")
        private Integer terminId;

        public DemoEntity() {
        }

        public Integer getId() {
            return id;
        }

        public Integer getTerminId() {
            return terminId;
        }
    }

