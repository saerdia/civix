#!/bin/bash

# Replace @OneToMany( with @JsonIgnore in all Java files
#sed -i 's/@OneToMany(/@JsonIgnore\n    @OneToMany(/g' *.java

# Add import com.fasterxml.jackson.annotation.JsonIgnore; before import java.io.Serializable; in all Java files
#sed -i '/import java\.io\.Serializable;/i import com.fasterxml.jackson.annotation.JsonIgnore;' *.java

# Replace javax.persistence with jakarta.persistence in all Java files

# Répertoire cible
TARGET_DIR="src/main/java/civix/core/model/entities"

# Remplace javax.persistence par jakarta.persistence uniquement dans ce répertoire
# Marquer les colonnes TELEPHONE_UNQ, EMAIL_UNQ, CREATED_AT, UPDATED_AT, ACTIVE_KEY,  comme insertable=false et updatable=false 
find "$TARGET_DIR" -name "*.java" -type f -print0 | while IFS= read -r -d '' file; do
	sed -i.bak \
		-e '/@Column(name = "TELEPHONE_UNQ")/s/@Column(name = "TELEPHONE_UNQ")/@Column(name = "TELEPHONE_UNQ", insertable = false, updatable = false)/' \
		-e '/@Column(name = "EMAIL_UNQ")/s/@Column(name = "EMAIL_UNQ")/@Column(name = "EMAIL_UNQ", insertable = false, updatable = false)/' \
		-e '/@Column(name = "ACTIVE_KEY")/s/@Column(name = "ACTIVE_KEY")/@Column(name = "ACTIVE_KEY", insertable = false, updatable = false)/' \
		-e '/@Column(name = "CREATED_AT")/s/@Column(name = "CREATED_AT")/@Column(name = "CREATED_AT", insertable = false, updatable = false)/' \
		-e '/@Column(name = "UPDATED_AT")/s/@Column(name = "UPDATED_AT")/@Column(name = "UPDATED_AT", insertable = false, updatable = false)/' \
		-e 's/javax\.persistence/jakarta.persistence/g' \
		"$file"
	rm "${file}.bak"
done