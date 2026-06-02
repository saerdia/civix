/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.model.entities;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

/**
 *
 * @author A1047782
 */
@Entity
@Table(name = "bureau_central")
@NamedQueries({
    @NamedQuery(name = "BureauCentral.findAll", query = "SELECT b FROM BureauCentral b")})
public class BureauCentral implements Serializable {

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
    @Basic(optional = false)
    @Column(name = "NOM")
    private String nom;
    @Basic(optional = false)
    @Column(name = "STATUT")
    private String statut;
    @Column(name = "ACTIVE_KEY", insertable = false, updatable = false)
    private Short activeKey;
    @JoinColumn(name = "COLLEGE_ID", referencedColumnName = "ID")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private College collegeId;
    @OneToMany(mappedBy = "bureauCentralId", fetch = FetchType.LAZY)
    private List<Bureau> bureauList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "bureauCentralId", fetch = FetchType.LAZY)
    private List<MembreBcv> membreBcvList;

    public BureauCentral() {
    }

    public BureauCentral(Integer id) {
        this.id = id;
    }

    public BureauCentral(Integer id, String nom, String statut) {
        this.id = id;
        this.nom = nom;
        this.statut = statut;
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

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Short getActiveKey() {
        return activeKey;
    }

    public void setActiveKey(Short activeKey) {
        this.activeKey = activeKey;
    }

    public College getCollegeId() {
        return collegeId;
    }

    public void setCollegeId(College collegeId) {
        this.collegeId = collegeId;
    }

    public List<Bureau> getBureauList() {
        return bureauList;
    }

    public void setBureauList(List<Bureau> bureauList) {
        this.bureauList = bureauList;
    }

    public List<MembreBcv> getMembreBcvList() {
        return membreBcvList;
    }

    public void setMembreBcvList(List<MembreBcv> membreBcvList) {
        this.membreBcvList = membreBcvList;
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
        if (!(object instanceof BureauCentral)) {
            return false;
        }
        BureauCentral other = (BureauCentral) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "civix.core.model.entities.BureauCentral[ id=" + id + " ]";
    }
    
}
