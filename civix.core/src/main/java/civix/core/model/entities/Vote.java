/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.model.entities;

import java.io.Serializable;
import jakarta.persistence.Basic;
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
import jakarta.persistence.Table;

/**
 *
 * @author A1047782
 */
@Entity
@Table(name = "vote")
@NamedQueries({
    @NamedQuery(name = "Vote.findAll", query = "SELECT v FROM Vote v")})
public class Vote implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "ID")
    private Integer id;
    @Basic(optional = false)
    @Lob
    @Column(name = "ENCRYPTED_BALLOT")
    private byte[] encryptedBallot;
    @Basic(optional = false)
    @Lob
    @Column(name = "ZK_PROOF")
    private byte[] zkProof;
    @Basic(optional = false)
    @Lob
    @Column(name = "HASH_INTEGRITY")
    private byte[] hashIntegrity;
    @Basic(optional = false)
    @Lob
    @Column(name = "BALLOT_HASH")
    private byte[] ballotHash;
    @JoinColumn(name = "URNE_ID", referencedColumnName = "ID")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Urne urneId;

    public Vote() {
    }

    public Vote(Integer id) {
        this.id = id;
    }

    public Vote(Integer id, byte[] encryptedBallot, byte[] zkProof, byte[] hashIntegrity, byte[] ballotHash) {
        this.id = id;
        this.encryptedBallot = encryptedBallot;
        this.zkProof = zkProof;
        this.hashIntegrity = hashIntegrity;
        this.ballotHash = ballotHash;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public byte[] getEncryptedBallot() {
        return encryptedBallot;
    }

    public void setEncryptedBallot(byte[] encryptedBallot) {
        this.encryptedBallot = encryptedBallot;
    }

    public byte[] getZkProof() {
        return zkProof;
    }

    public void setZkProof(byte[] zkProof) {
        this.zkProof = zkProof;
    }

    public byte[] getHashIntegrity() {
        return hashIntegrity;
    }

    public void setHashIntegrity(byte[] hashIntegrity) {
        this.hashIntegrity = hashIntegrity;
    }

    public byte[] getBallotHash() {
        return ballotHash;
    }

    public void setBallotHash(byte[] ballotHash) {
        this.ballotHash = ballotHash;
    }

    public Urne getUrneId() {
        return urneId;
    }

    public void setUrneId(Urne urneId) {
        this.urneId = urneId;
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
        if (!(object instanceof Vote)) {
            return false;
        }
        Vote other = (Vote) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "civix.core.model.entities.Vote[ id=" + id + " ]";
    }
    
}
