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
@Table(name = "bureau")
@NamedQueries({
    @NamedQuery(name = "Bureau.findAll", query = "SELECT b FROM Bureau b")})
public class Bureau implements Serializable {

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
    @JoinColumn(name = "BUREAU_CENTRAL_ID", referencedColumnName = "ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private BureauCentral bureauCentralId;
    @JoinColumn(name = "COLLEGE_ID", referencedColumnName = "ID")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private College collegeId;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "bureauId", fetch = FetchType.LAZY)
    private List<MembreBv> membreBvList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "bureauId", fetch = FetchType.LAZY)
    private List<Urne> urneList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "bureauId", fetch = FetchType.LAZY)
    private List<Electeur> electeurList;

    public Bureau() {
    }

    public Bureau(Integer id) {
        this.id = id;
    }

    public Bureau(Integer id, String nom, String statut) {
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

    public BureauCentral getBureauCentralId() {
        return bureauCentralId;
    }

    public void setBureauCentralId(BureauCentral bureauCentralId) {
        this.bureauCentralId = bureauCentralId;
    }

    public College getCollegeId() {
        return collegeId;
    }

    public void setCollegeId(College collegeId) {
        this.collegeId = collegeId;
    }

    public List<MembreBv> getMembreBvList() {
        return membreBvList;
    }

    public void setMembreBvList(List<MembreBv> membreBvList) {
        this.membreBvList = membreBvList;
    }

    public List<Urne> getUrneList() {
        return urneList;
    }

    public void setUrneList(List<Urne> urneList) {
        this.urneList = urneList;
    }

    public List<Electeur> getElecteurList() {
        return electeurList;
    }

    public void setElecteurList(List<Electeur> electeurList) {
        this.electeurList = electeurList;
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
        if (!(object instanceof Bureau)) {
            return false;
        }
        Bureau other = (Bureau) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "civix.core.model.entities.Bureau[ id=" + id + " ]";
    }
    
}
