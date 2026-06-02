/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.model.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

/**
 *
 * @author A1047782
 */
@Entity
@Table(name = "regle_electoral")
@NamedQueries({
    @NamedQuery(name = "RegleElectoral.findAll", query = "SELECT r FROM RegleElectoral r")})
public class RegleElectoral implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "ID")
    private Integer id;
    @Column(name = "CREATED_AT", insertable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
    @Column(name = "UPDATED_AT", insertable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Column(name = "QUORUM")
    private BigDecimal quorum;
    @Column(name = "MAJORITE_ABSOLUE")
    private Short majoriteAbsolue;
    @Column(name = "MAJORITE_POURCENTAGE")
    private BigDecimal majoritePourcentage;
    @Column(name = "SEUIL_ACCES_TOUR_SUIVANT")
    private BigDecimal seuilAccesTourSuivant;
    @Column(name = "MAX_CANDIDATS_TOUR_SUIVANT")
    private Integer maxCandidatsTourSuivant;
    @Column(name = "MODE_REPARTITION")
    private String modeRepartition;
    @Column(name = "SEUIL_ELIMINATION")
    private BigDecimal seuilElimination;
    @JoinColumn(name = "TOUR_ID", referencedColumnName = "ID")
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    private Tour tourId;

    public RegleElectoral() {
    }

    public RegleElectoral(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public BigDecimal getQuorum() {
        return quorum;
    }

    public void setQuorum(BigDecimal quorum) {
        this.quorum = quorum;
    }

    public Short getMajoriteAbsolue() {
        return majoriteAbsolue;
    }

    public void setMajoriteAbsolue(Short majoriteAbsolue) {
        this.majoriteAbsolue = majoriteAbsolue;
    }

    public BigDecimal getMajoritePourcentage() {
        return majoritePourcentage;
    }

    public void setMajoritePourcentage(BigDecimal majoritePourcentage) {
        this.majoritePourcentage = majoritePourcentage;
    }

    public BigDecimal getSeuilAccesTourSuivant() {
        return seuilAccesTourSuivant;
    }

    public void setSeuilAccesTourSuivant(BigDecimal seuilAccesTourSuivant) {
        this.seuilAccesTourSuivant = seuilAccesTourSuivant;
    }

    public Integer getMaxCandidatsTourSuivant() {
        return maxCandidatsTourSuivant;
    }

    public void setMaxCandidatsTourSuivant(Integer maxCandidatsTourSuivant) {
        this.maxCandidatsTourSuivant = maxCandidatsTourSuivant;
    }

    public String getModeRepartition() {
        return modeRepartition;
    }

    public void setModeRepartition(String modeRepartition) {
        this.modeRepartition = modeRepartition;
    }

    public BigDecimal getSeuilElimination() {
        return seuilElimination;
    }

    public void setSeuilElimination(BigDecimal seuilElimination) {
        this.seuilElimination = seuilElimination;
    }

    public Tour getTourId() {
        return tourId;
    }

    public void setTourId(Tour tourId) {
        this.tourId = tourId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof RegleElectoral)) {
            return false;
        }
        RegleElectoral other = (RegleElectoral) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "civix.core.model.entities.RegleElectoral[ id=" + id + " ]";
    }
    
}
