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
@Table(name = "liste")
@NamedQueries({
    @NamedQuery(name = "Liste.findAll", query = "SELECT l FROM Liste l")})
public class Liste implements Serializable {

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
    @Column(name = "TYPE")
    private String type;
    @Lob
    @Column(name = "DESCRIPTION")
    private String description;
    @Column(name = "COULEUR")
    private String couleur;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "listeId", fetch = FetchType.LAZY)
    private List<Participation> participationList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "listeId", fetch = FetchType.LAZY)
    private List<Candidat> candidatList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "listeId", fetch = FetchType.LAZY)
    private List<FormationListe> formationListeList;
    @JoinColumn(name = "SCRUTIN_ID", referencedColumnName = "ID")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Scrutin scrutinId;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "listeId", fetch = FetchType.LAZY)
    private List<ResultatListe> resultatListeList;

    public Liste() {
    }

    public Liste(Integer id) {
        this.id = id;
    }

    public Liste(Integer id, String nom, String type) {
        this.id = id;
        this.nom = nom;
        this.type = type;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCouleur() {
        return couleur;
    }

    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }

    public List<Participation> getParticipationList() {
        return participationList;
    }

    public void setParticipationList(List<Participation> participationList) {
        this.participationList = participationList;
    }

    public List<Candidat> getCandidatList() {
        return candidatList;
    }

    public void setCandidatList(List<Candidat> candidatList) {
        this.candidatList = candidatList;
    }

    public List<FormationListe> getFormationListeList() {
        return formationListeList;
    }

    public void setFormationListeList(List<FormationListe> formationListeList) {
        this.formationListeList = formationListeList;
    }

    public Scrutin getScrutinId() {
        return scrutinId;
    }

    public void setScrutinId(Scrutin scrutinId) {
        this.scrutinId = scrutinId;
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
        if (!(object instanceof Liste)) {
            return false;
        }
        Liste other = (Liste) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "civix.core.model.entities.Liste[ id=" + id + " ]";
    }
    
}
