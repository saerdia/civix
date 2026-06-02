#!/bin/bash

# Replace @OneToMany( with @JsonIgnore in all Java files
#sed -i 's/@OneToMany(/@JsonIgnore\n    @OneToMany(/g' *.java

# Add import com.fasterxml.jackson.annotation.JsonIgnore; before import java.io.Serializable; in all Java files
#sed -i '/import java\.io\.Serializable;/i import com.fasterxml.jackson.annotation.JsonIgnore;' *.java

# Replace javax.persistence with jakarta.persistence in all Java files

# Répertoire cible
TARGET_DIR="src/main/java/civix/election/domain/entities/civix"

# Remplace javax.persistence par jakarta.persistence uniquement dans ce répertoire
find "$TARGET_DIR" -name "*.java" -type f -print0 | while IFS= read -r -d '' file; do
    sed -i.bak 's/javax\.persistence/jakarta.persistence/g' "$file"
    rm "${file}.bak"
done