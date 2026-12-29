// Copie les données de l'ancienne base vers catalogue_db et avis_db (l'ancienne reste intacte).
// Peut être relancé sans créer de doublons.
const ancienne = db.getSiblingDB("catalogue_avis_db");
const catalogue = db.getSiblingDB("catalogue_db");
const avis = db.getSiblingDB("avis_db");

function copier(nom, cible) {
  ancienne.getCollection(nom).find().forEach(d => {
    delete d._class; // ancien nom de package Java
    cible.getCollection(nom).replaceOne({ _id: d._id }, d, { upsert: true });
  });
  print(nom + " : " + cible.getCollection(nom).countDocuments());
}

["categories", "produits", "images_produit"].forEach(n => copier(n, catalogue));
["avis", "commentaires"].forEach(n => copier(n, avis));

// Initialiser noteMoyenne et nombreAvis des produits existants
const valeurs = { UN: 1, DEUX: 2, TROIS: 3, QUATRE: 4, CINQ: 5 };
catalogue.produits.find().forEach(p => {
  const id = p._id.toHexString ? p._id.toHexString() : String(p._id);
  const notes = avis.avis.find({ produitId: id }).toArray().map(a => valeurs[a.note]);
  const moyenne = notes.length ? notes.reduce((s, n) => s + n, 0) / notes.length : 0;
  catalogue.produits.updateOne({ _id: p._id },
    { $set: { noteMoyenne: Double(moyenne), nombreAvis: notes.length } });
});
print("Migration terminée");
