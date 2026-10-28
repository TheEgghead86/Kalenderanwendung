package kalenderAnwendung.domaenen.terminTeilnehmerEntity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class TerminTeilnehmerId implements Serializable {

    private Integer terminId;
    private Integer userId;

    public TerminTeilnehmerId() {}

    public TerminTeilnehmerId(Integer terminId, Integer userId) {
        this.terminId = terminId;
        this.userId = userId;
    }

    public Integer getTerminId() {
        return terminId;
    }

    public void setTerminId(Integer terminId) {
        this.terminId = terminId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TerminTeilnehmerId that = (TerminTeilnehmerId) o;
        return Objects.equals(terminId, that.terminId) && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(terminId, userId);
    }
}