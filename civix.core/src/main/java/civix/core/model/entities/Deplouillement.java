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
import jakarta.persistence.Lob;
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
@Table(name = "deplouillement")
@NamedQueries({
    @NamedQuery(name = "Deplouillement.findAll", query = "SELECT d FROM Deplouillement d")})
public class Deplouillement implements Serializable {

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
    @Column(name = "STARTED_AT")
    @Temporal(TemporalType.TIMESTAMP)
    private Date startedAt;
    @Column(name = "FINISHED_AT")
    @Temporal(TemporalType.TIMESTAMP)
    private Date finishedAt;
    @Basic(optional = false)
    @Lob
    @Column(name = "HASH_RESULTAT")
    private byte[] hashResultat;
    @Basic(optional = false)
    @Column(name = "VERSION")
    private int version;
    @Basic(optional = false)
    @Column(name = "STATUT")
    private String statut;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "deplouillementId", fetch = FetchType.LAZY)
    private List<ResultatCandidat> resultatCandidatList;
    @JoinColumn(name = "URNE_ID", referencedColumnName = "ID")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Urne urneId;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "deplouillementId", fetch = FetchType.LAZY)
    private List<ResultatListe> resultatListeList;

    public Deplouillement() {
    }

    public Deplouillement(Integer id) {
        this.id = id;
    }

    public Deplouillement(Integer id, Date startedAt, byte[] hashResultat, int version, String statut) {
        this.id = id;
        this.startedAt = startedAt;
        this.hashResultat = hashResultat;
        this.version = version;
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

    public Date getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Date startedAt) {
        this.startedAt = startedAt;
    }

    public Date getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(Date finishedAt) {
        this.finishedAt = finishedAt;
    }

    public byte[] getHashResultat() {
        return hashResultat;
    }

    public void setHashResultat(byte[] hashResultat) {
        this.hashResultat = hashResultat;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public List<ResultatCandidat> getResultatCandidatList() {
        return resultatCandidatList;
    }

    public void setResultatCandidatList(List<ResultatCandidat> resultatCandidatList) {
        this.resultatCandidatList = resultatCandidatList;
    }

    public Urne getUrneId() {
        return urneId;
    }

    public void setUrneId(Urne urneId) {
        this.urneId = urneId;
    }

    public List<ResultatListe> getResultatListeList() {
        return resultatListeList;
    }

    public void setResultatListeList(List<ResultatListe> resultatListeList) {
        this.resultatListeList = resultatListeList;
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
        if (!(object instanceof Deplouillement)) {
            return false;
        }
        Deplouillement other = (Deplouillement) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "civix.core.model.entities.Deplouillement[ id=" + id + " ]";
    }
    
}
