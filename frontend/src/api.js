import { authHeader } from "./auth";

async function request(path, options = {}) {
  const headers = {
    ...(options.body ? { "Content-Type": "application/json" } : {}),
    ...(await authHeader()),
    ...options.headers,
  };
  const response = await fetch(path, { ...options, headers });
  if (response.status === 204) return null;
  const text = await response.text();
  let data = null;
  if (text) {
    try { data = JSON.parse(text); } catch { data = { message: text }; }
  }
  if (!response.ok) {
    const message = data?.message || data?.error || data?.erreur || response.statusText;
    const error = new Error(message || `Erreur ${response.status}`);
    error.status = response.status;
    throw error;
  }
  return data;
}

export const api = {
  produits: () => request("/CatalogueService/produit/afficherListProduit"),
  produitsVendeur: () => request("/CatalogueService/produit/mesProduits"),
  rattacherProduitVendeur: (id) => request(`/CatalogueService/produit/${encodeURIComponent(id)}/rattacher`, { method: "PUT" }),
  supprimerProduit: (id) => request(`/CatalogueService/produit/supprimerProduit/${encodeURIComponent(id)}`, { method: "DELETE" }),
  ajouterStock: (id, quantite) => request(`/CatalogueService/produit/ajouterStock/${encodeURIComponent(id)}?quantite=${quantite}`, { method: "PUT" }),
  gainsVendeur: () => request("/api/commandes/vendeur/gains"),
  rechercher: (nom) =>
    request(`/CatalogueService/produit/rechercherProduit?nom=${encodeURIComponent(nom)}`),
  categories: () => request("/CatalogueService/categorie/afficherListCategorie"),
  ajouterCategorie: (body) =>
    request("/CatalogueService/categorie/ajouterCategorie", {
      method: "POST",
      body: JSON.stringify(body),
    }),
  ajouterProduit: (body) =>
    request("/CatalogueService/produit/ajouterProduit", {
      method: "POST",
      body: JSON.stringify(body),
    }),
  imagesProduit: (produitId) =>
    request(`/CatalogueService/imageProduit/afficherImagesParProduit/${encodeURIComponent(produitId)}`),
  ajouterImageProduit: (produitId, body) =>
    request(`/CatalogueService/imageProduit/ajouterImageEtAffecter/${encodeURIComponent(produitId)}`, {
      method: "POST",
      body: JSON.stringify(body),
    }),
  panier: () => request("/api/panier/me"),
  ajouterAuPanier: (produitId, quantite) =>
    request("/api/panier/me/lignes", {
      method: "POST",
      body: JSON.stringify({ produitId, quantite }),
    }),
  retirerLigne: (ligneId) => request(`/api/panier/me/lignes/${ligneId}`, { method: "DELETE" }),
  commandes: () => request("/api/commandes/me"),
  toutesCommandes: () => request("/api/commandes"),
  annulerCommande: (orderId) => request(`/api/commandes/${orderId}/annuler`, { method: "PATCH" }),
  passerCommande: (adresse) =>
    request("/api/commandes/me", {
      method: "POST",
      body: JSON.stringify({ adresse, remise: 0 }),
    }),
  initierPaiement: (orderId, mode) =>
    request("/api/paiements", {
      method: "POST",
      body: JSON.stringify({ orderId: Number(orderId), mode }),
    }),
  paiementCommande: (orderId) => request(`/api/paiements/commande/${orderId}`),
  livraisonCommande: (orderId) => request(`/api/livraisons/commande/${orderId}`),
  verifierPaiement: (orderId) =>
    request(`/api/paiements/commande/${orderId}/verifier`),
  transporteurs: () => request("/api/transporteurs"),
  creerTransporteur: (body) =>
    request("/api/transporteurs", { method: "POST", body: JSON.stringify(body) }),
  expedier: (id, transporteurId, poids) =>
    request(`/api/livraisons/${id}/expedier`, {
      method: "PUT",
      body: JSON.stringify({ transporteurId: Number(transporteurId), poids: Number(poids) }),
    }),
  changerStatutLivraison: (id, statut, commentaire) =>
    request(`/api/livraisons/${id}/statut`, {
      method: "PUT",
      body: JSON.stringify({ statut, commentaire }),
    }),
  conversations: () => request("/api/conversations"),
  messages: (conversationId, page = 0, size = 50) =>
    request(`/api/conversations/${conversationId}/messages?page=${page}&size=${size}`),
  envoyerMessage: (conversationId, contenu) =>
    request(`/api/conversations/${conversationId}/messages`, {
      method: "POST",
      body: JSON.stringify({ contenu }),
    }),
  marquerMessageLu: (messageId) => request(`/api/messages/${messageId}/read`, { method: "PUT" }),
  reclamationCategories: () => request("/api/reclamation-categories/active"),
  reclamations: (customerId) => request(customerId == null ? "/api/reclamations" : `/api/reclamations/customer/${customerId}`),
  creerReclamation: (body) => request("/api/reclamations", { method: "POST", body: JSON.stringify(body) }),
  assignerReclamation: (id, assignedAgent) => request(`/api/reclamations/${id}/assign`, { method: "PATCH", body: JSON.stringify({ assignedAgent }) }),
  changerStatutReclamation: (id, body) => request(`/api/reclamations/${id}/status`, { method: "PATCH", body: JSON.stringify(body) }),
  compteFidelite: (customerId) => request(`/api/loyalty-accounts/customer/${customerId}`),
  niveauxFidelite: () => request("/api/loyalty-levels"),
  transactionsFidelite: (accountId) => request(`/api/points-transactions/account/${accountId}`),
};
