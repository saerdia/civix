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
@Table(name = "electeur")
@NamedQueries({
    @NamedQuery(name = "Electeur.findAll", query = "SELECT e FROM Electeur e")})
public class Electeur implements Serializable {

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
    @Column(name = "NUMERO_ELECTEUR")
    private String numeroElecteur;
    @Basic(optional = false)
    @Column(name = "STATUT")
    private String statut;
    @JoinColumn(name = "BUREAU_ID", referencedColumnName = "ID")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Bureau bureauId;
    @JoinColumn(name = "UTILISATEUR_ID", referencedColumnName = "ID")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Utilisateur utilisateurId;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "electeurId", fetch = FetchType.LAZY)
    private List<Emargement> emargementList;

    public Electeur() {
    }

    public Electeur(Integer id) {
        this.id = id;
    }

    public Electeur(Integer id, String numeroElecteur, String statut) {
        this.id = id;
        this.numeroElecteur = numeroElecteur;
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

    public String getNumeroElecteur() {
        return numeroElecteur;
    }

    public void setNumeroElecteur(String numeroElecteur) {
        this.numeroElecteur = numeroElecteur;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Bureau getBureauId() {
        return bureauId;
    }

    public void setBureauId(Bureau bureauId) {
        this.bureauId = bureauId;
    }

    public Utilisateur getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Utilisateur utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public List<Emargement> getEmargementList() {
        return emargementList;
    }

    public void setEmargementList(List<Emargement> emargementList) {
        this.emargementList = emargementList;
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
        if (!(object instanceof Electeur)) {
            return false;
        }
        Electeur other = (Electeur) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "civix.core.model.entities.Electeur[ id=" + id + " ]";
    }
    
}
