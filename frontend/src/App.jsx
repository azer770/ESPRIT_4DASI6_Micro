import { useEffect, useState } from "react";
import { api } from "./api";
import { initAuth, isAuthenticated, login, logout, profile } from "./auth";

const PAGES = {
  catalogue: { id: "catalogue", label: "Catalogue" },
  panier: { id: "panier", label: "Panier" },
  commandes: { id: "commandes", label: "Mes commandes" },
  caisse: { id: "caisse", label: "Caisse vendeur" },
  fidelite: { id: "fidelite", label: "Fidélité" },
  livraisons: { id: "livraisons", label: "Gestion expéditions" },
  reclamations: { id: "reclamations", label: "Réclamations" },
  messagerie: { id: "messagerie", label: "Conversations" },
};

const emptyAdresse = { rue: "", ville: "", codePostal: "", telephone: "" };

function cleProduit(produit) {
  return `${String(produit.nom || "").trim().toLocaleLowerCase("fr-FR")}::${produit.categorieId || ""}`;
}

function produitsSansDoublons(items) {
  return [...new Map((items || []).map((item) => [cleProduit(item), item])).values()];
}

export default function App() {
  const [ready, setReady] = useState(false);
  const [page, setPage] = useState("catalogue");
  const [error, setError] = useState("");
  const [user, setUser] = useState(null);

  useEffect(() => {
    initAuth()
      .then(() => {
        setUser(isAuthenticated() ? profile() : null);
        setReady(true);
      })
      .catch((err) => {
        setError(err.message || "Keycloak indisponible");
        setReady(true);
      });
  }, []);

  const roles = new Set(user?.roles || []);
  const isClient = roles.has("CLIENT");
  const isSeller = roles.has("VENDEUR");
  const canManageDeliveries = user?.roles?.some((role) => role === "SUPPORT" || role === "ADMIN");
  const canManageReclamations = user?.roles?.some((role) => role === "SUPPORT" || role === "ADMIN");
  const canUseMessaging = isClient || canManageReclamations;
  const visiblePages = !user
    ? [PAGES.catalogue]
    : [
        ...((isClient || isSeller) ? [PAGES.catalogue] : []),
        ...(isSeller ? [PAGES.caisse] : []),
        ...(isClient ? [PAGES.panier, PAGES.commandes] : []),
        ...(isClient ? [PAGES.fidelite] : []),
        ...(canManageDeliveries ? [PAGES.livraisons] : []),
        ...((isClient || canManageReclamations) ? [PAGES.reclamations, PAGES.messagerie] : []),
      ];

  useEffect(() => {
    if (!visiblePages.some((item) => item.id === page)) {
      setPage(visiblePages[0]?.id || "catalogue");
    }
  }, [page, user]);

  if (!ready) return <main>Connexion au serveur d'authentification…</main>;

  return (
    <div className="app-shell">
      <aside className="app-sidebar">
        <div className="sidebar-brand"><span className="brand-mark" aria-hidden="true">V</span><div><h1>Vendo</h1><span className="brand-subtitle">Votre espace e-commerce</span></div></div>
        <nav className="sidebar-nav" aria-label="Navigation principale">
          {visiblePages.map((item) => (
            <button key={item.id} className={`ghost sidebar-link ${page === item.id ? "active" : ""}`} aria-current={page === item.id ? "page" : undefined} onClick={() => setPage(item.id)}>
              {item.label}
            </button>
          ))}
        </nav>
        <div className="sidebar-account">
          {user ? <><div className="sidebar-profile"><span className="profile-avatar" aria-hidden="true">{user.username?.charAt(0).toUpperCase()}</span><div><span className="sidebar-username">{user.username}</span><small>{isClient ? "Client" : isSeller ? "Vendeur" : roles.has("ADMIN") ? "Administrateur" : "Support"}</small></div></div><button className="ghost sidebar-link" onClick={logout}>Déconnexion</button></> : <button className="sidebar-link" onClick={login}>Connexion</button>}
        </div>
      </aside>
      <div className="app-main">
        <main className="stack">
        {error && <div className="error">{error}</div>}
        {page === "catalogue" && visiblePages.some((item) => item.id === "catalogue") && (
          <Catalogue
            user={user}
            canShop={!user || isClient}
            canSell={isSeller}
            onError={setError}
            onAdded={() => setPage("panier")}
          />
        )}
        {page === "panier" && <Panier user={user} onError={setError} onOrdered={() => setPage("commandes")} />}
        {page === "commandes" && <Commandes user={user} onError={setError} onNavigate={setPage} />}
        {page === "caisse" && isSeller && <Caisse user={user} onError={setError} />}
        {page === "fidelite" && isClient && <Fidelite user={user} onError={setError} />}
        {page === "livraisons" && (
          <Livraisons user={user} canShop={isClient} canManage={canManageDeliveries} onError={setError} onNavigate={setPage} />
        )}
        {page === "reclamations" && <Reclamations user={user} isStaff={canManageReclamations} onError={setError} onNavigate={setPage} />}
        {page === "messagerie" && canUseMessaging && <Messagerie user={user} isStaff={canManageReclamations} onError={setError} />}
        </main>
      </div>
    </div>
  );
}

function Fidelite({ user, onError }) {
  const [account, setAccount] = useState(null);
  const [levels, setLevels] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);

  async function load() {
    if (!user?.userId) return;
    setLoading(true);
    try {
      const [loyaltyAccount, loyaltyLevels] = await Promise.all([
        api.compteFidelite(user.userId).catch((err) => { if (err.status === 404) return null; throw err; }),
        api.niveauxFidelite(),
      ]);
      setAccount(loyaltyAccount);
      setLevels(loyaltyLevels || []);
      setTransactions(loyaltyAccount ? await api.transactionsFidelite(loyaltyAccount.id) : []);
      onError("");
    } catch (err) { onError(readableError(err)); }
    finally { setLoading(false); }
  }

  useEffect(() => { load(); }, [user]);

  return (
    <section className="stack loyalty-page">
      <div className="delivery-heading"><div><p className="eyebrow">PROGRAMME CLIENT</p><h2>Ma fidélité</h2><p className="empty">Les points sont ajoutés après confirmation du paiement et bonusés à la livraison.</p></div><button className="ghost" onClick={load} disabled={loading}>Actualiser</button></div>
      {loading ? <p className="empty">Chargement du compte…</p> : !account ? <article className="card empty-state"><strong>Votre compte fidélité sera créé à votre première commande payée.</strong><p>Les points et leur historique apparaîtront ici après confirmation du paiement.</p></article> : <>
        <article className="card loyalty-summary"><div><p className="eyebrow">SOLDE DE POINTS</p><strong className="loyalty-points">{account.totalPoints}</strong></div><div><p className="eyebrow">NIVEAU</p><strong>{account.level?.name || "Niveau de départ"}</strong></div><div><p className="eyebrow">AVANTAGES</p><strong>{account.level ? `${Number(account.level.rewardRate) * 100}%` : "À découvrir"}</strong></div></article>
        <section className="card stack"><h3>Historique des points</h3>{!transactions.length ? <p className="empty">Aucune transaction pour le moment.</p> : <div className="loyalty-transactions">{transactions.map((transaction) => <article className="loyalty-transaction" key={transaction.id}><div><strong>{transaction.description || transaction.type}</strong><small>{transaction.orderId ? `Commande #${transaction.orderId} · ` : ""}{transaction.transactionDate ? new Date(transaction.transactionDate).toLocaleString("fr-FR") : ""}</small></div><strong className={transaction.type === "EARN" ? "points-earned" : "points-spent"}>{transaction.type === "EARN" ? "+" : "−"}{transaction.points} pts</strong></article>)}</div>}</section>
        <section className="card stack"><h3>Niveaux du programme</h3>{!levels.length ? <p className="empty">Les niveaux seront affichés ici.</p> : <div className="loyalty-levels">{levels.map((level) => <article className={`loyalty-level ${account.level?.id === level.id ? "current" : ""}`} key={level.id}><strong>{level.name}</strong><span>{level.minPoints}–{level.maxPoints} points</span><span>Avantage {Number(level.rewardRate) * 100}%</span></article>)}</div>}</section>
      </>}
    </section>
  );
}

function Reclamations({ user, isStaff, onError, onNavigate }) {
  const [items, setItems] = useState([]);
  const [categories, setCategories] = useState([]);
  const [orders, setOrders] = useState([]);
  const [draft, setDraft] = useState({ subject: "", description: "", categoryId: "", orderId: "", priority: "MEDIUM" });
  const [resolutionNotes, setResolutionNotes] = useState({});
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState("");

  async function load() {
    if (!user) return;
    try {
      const [result, categoryList, orderList] = await Promise.all([
        api.reclamations(isStaff ? null : user.userId),
        api.reclamationCategories(),
        isStaff ? Promise.resolve([]) : api.commandes().catch(() => []),
      ]);
      setItems(result || []);
      setCategories(categoryList || []);
      setOrders(orderList || []);
      onError("");
    } catch (err) { onError(readableError(err)); }
  }

  useEffect(() => { load(); }, [user, isStaff]);

  async function create(event) {
    event.preventDefault();
    setBusy(true);
    setNotice("");
    try {
      await api.creerReclamation({
        customerId: user.userId, orderId: draft.orderId || null,
        subject: draft.subject.trim(), description: draft.description.trim(),
        categoryId: draft.categoryId ? Number(draft.categoryId) : null, priority: draft.priority,
      });
      setDraft({ subject: "", description: "", categoryId: "", orderId: "", priority: "MEDIUM" });
      setNotice("Réclamation envoyée. Le support pourra la prendre en charge et ouvrir une conversation.");
      await load();
    } catch (err) { onError(readableError(err)); }
    finally { setBusy(false); }
  }

  function staffAgentRef() {
    return user?.userId != null ? String(user.userId) : user?.username;
  }

  function hasNumericAgent(value) {
    return /^(?:support)?\d+$/i.test(String(value || "").trim());
  }

  function formatAssignedAgent(assignedAgent) {
    if (!assignedAgent) return " · En attente d'affectation";
    if (user?.userId != null && String(assignedAgent).trim() === String(user.userId)) {
      return ` · Agent ${user.username}`;
    }
    return ` · Agent ${assignedAgent}`;
  }

  async function takeOwnership(item) {
    setBusy(true);
    try {
      await api.assignerReclamation(item.id, staffAgentRef());
      setNotice(`Réclamation ${item.reference} prise en charge. La conversation support est en cours d'ouverture.`);
      await load();
    } catch (err) { onError(readableError(err)); }
    finally { setBusy(false); }
  }

  async function updateStatus(item, status) {
    setBusy(true);
    try {
      await api.changerStatutReclamation(item.id, {
        status,
        assignedAgent: hasNumericAgent(item.assignedAgent) ? item.assignedAgent : (isStaff ? staffAgentRef() : item.assignedAgent),
        resolutionNote: resolutionNotes[item.id] ?? item.resolutionNote ?? "",
      });
      setNotice(`Statut de ${item.reference} mis à jour.`);
      await load();
    } catch (err) { onError(readableError(err)); }
    finally { setBusy(false); }
  }

  return (
    <section className="stack claims-page">
      <div className="delivery-heading"><div><p className="eyebrow">SUIVI DU SUPPORT</p><h2>{isStaff ? "File des réclamations" : "Mes réclamations"}</h2><p className="empty">Un ticket suit le problème; la messagerie sert aux échanges avec le support.</p></div><button className="ghost" onClick={load} disabled={busy}>Actualiser</button></div>
      {notice && <div className="notice" role="status">{notice}</div>}
      {!isStaff && <form className="card stack claim-form" onSubmit={create}>
        <h3>Déposer une réclamation</h3>
        <div className="row">
          <input required maxLength="150" placeholder="Sujet" value={draft.subject} onChange={(event) => setDraft({ ...draft, subject: event.target.value })} />
          <select value={draft.categoryId} onChange={(event) => setDraft({ ...draft, categoryId: event.target.value })}><option value="">Catégorie (facultatif)</option>{categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}</select>
          <select value={draft.orderId} onChange={(event) => setDraft({ ...draft, orderId: event.target.value })}><option value="">Sans commande associée</option>{orders.map((order) => <option key={order.id} value={order.id}>Commande #{order.id}</option>)}</select>
          <select aria-label="Priorité" value={draft.priority} onChange={(event) => setDraft({ ...draft, priority: event.target.value })}><option value="LOW">Basse</option><option value="MEDIUM">Normale</option><option value="HIGH">Haute</option><option value="URGENT">Urgente</option></select>
        </div>
        <textarea required maxLength="5000" rows="4" placeholder="Décrivez le problème et ce que vous attendez du support" value={draft.description} onChange={(event) => setDraft({ ...draft, description: event.target.value })} />
        <button type="submit" disabled={busy}>{busy ? "Envoi…" : "Envoyer au support"}</button>
      </form>}
      {!items.length ? <article className="card empty-state"><strong>{isStaff ? "Aucun ticket" : "Aucune réclamation"}</strong><p>{isStaff ? "Les nouvelles demandes apparaîtront ici." : "Vos demandes et leur avancement apparaîtront ici."}</p></article> : <div className="stack">{items.map((item) => (
        <article className="card claim-card" key={item.id}>
          <div className="delivery-card-head"><div><p className="eyebrow">{item.reference}{item.orderId ? ` · COMMANDE #${item.orderId}` : ""}</p><h3>{item.subject}</h3></div><span className={`badge ${item.status === "RESOLVED" || item.status === "CLOSED" ? "success" : ""}`}>{item.status}</span></div>
          <p className="claim-description">{item.description}</p>
          <p className="empty">Priorité {item.priority} · {item.category?.name || "Sans catégorie"}{formatAssignedAgent(item.assignedAgent)}</p>
          {item.resolutionNote && <p><strong>Réponse du support :</strong> {item.resolutionNote}</p>}
          <div className="row">
            {isStaff && item.status !== "CLOSED" && (!item.assignedAgent || !hasNumericAgent(item.assignedAgent)) && (
              <button disabled={busy} onClick={() => takeOwnership(item)}>
                {item.assignedAgent ? "Ouvrir la conversation support" : "Prendre en charge"}
              </button>
            )}
            <button className="ghost" onClick={() => onNavigate("messagerie")}>Voir les conversations</button>
            {isStaff && <><select aria-label={`Statut ${item.reference}`} value={item.status} onChange={(event) => updateStatus(item, event.target.value)} disabled={busy}>
              <option value="OPEN">Ouverte</option><option value="IN_PROGRESS">En cours</option><option value="WAITING_CUSTOMER">Attente client</option><option value="RESOLVED">Résolue</option><option value="REJECTED">Rejetée</option><option value="CLOSED">Clôturée</option>
            </select><input aria-label="Note de résolution" maxLength="2000" placeholder="Note de résolution" value={resolutionNotes[item.id] ?? item.resolutionNote ?? ""} onChange={(event) => setResolutionNotes({ ...resolutionNotes, [item.id]: event.target.value })} /></>}
          </div>
        </article>
      ))}</div>}
    </section>
  );
}

function Messagerie({ user, isStaff, onError }) {
  const [conversations, setConversations] = useState([]);
  const [selected, setSelected] = useState(null);
  const [messages, setMessages] = useState([]);
  const [contenu, setContenu] = useState("");
  const [loading, setLoading] = useState(false);
  const [sending, setSending] = useState(false);
  const [conversationError, setConversationError] = useState("");

  async function loadConversations() {
    setLoading(true);
    try {
      const result = await api.conversations();
      setConversations(result || []);
      setConversationError("");
      onError("");
      if (selected) {
        const updated = (result || []).find((item) => item.id === selected.id);
        if (updated) setSelected(updated);
        else { setSelected(null); setMessages([]); }
      }
    } catch (err) {
      setConversationError("Impossible de charger les conversations. Vérifiez la connexion et réessayez.");
    } finally {
      setLoading(false);
    }
  }

  async function loadMessages(conversationId, markRead = false) {
    try {
      const result = await api.messages(conversationId);
      const list = result?.content || [];
      if (markRead && user.userId != null) {
        const unread = list.filter((message) => !message.lu && Number(message.senderId) !== Number(user.userId));
        await Promise.all(unread.map((message) => api.marquerMessageLu(message.id)));
        if (unread.length) {
          setMessages(list.map((message) => unread.some((item) => item.id === message.id) ? { ...message, lu: true } : message));
          await loadConversations();
          return;
        }
      }
      setMessages(list);
    } catch (err) {
      onError(readableError(err));
    }
  }

  useEffect(() => {
    loadConversations();
  }, [user]);

  async function openConversation(conversation) {
    setSelected(conversation);
    setMessages([]);
    await loadMessages(conversation.id, true);
  }

  async function sendMessage(event) {
    event.preventDefault();
    if (!selected || !contenu.trim() || !selected.active) return;
    setSending(true);
    try {
      const message = await api.envoyerMessage(selected.id, contenu.trim());
      setMessages((current) => [...current, message]);
      setContenu("");
      await loadConversations();
    } catch (err) {
      onError(readableError(err));
    } finally {
      setSending(false);
    }
  }

  return (
    <section className="stack messaging-page">
      <div className="delivery-heading">
        <div>
          <p className="eyebrow">{isStaff ? "ESPACE SUPPORT" : "AIDE CLIENT"}</p>
          <h2>{isStaff ? "Conversations clients" : "Mes conversations"}</h2>
          <p className="empty">{isStaff ? "Répondez aux conversations ouvertes depuis les réclamations." : "Échangez avec le support au sujet de votre demande."}</p>
        </div>
        <button className="ghost" onClick={() => { loadConversations(); if (selected) loadMessages(selected.id, true); }} disabled={loading}>
          {loading ? "Actualisation…" : "Actualiser"}
        </button>
      </div>
      <div className="messaging-layout">
        <aside className="card conversation-list">
          <div className="conversation-list-heading"><h3>Conversations</h3><span>{conversations.length}</span></div>
          {conversationError ? <div className="conversation-feedback" role="alert"><p>{conversationError}</p><button className="ghost" onClick={loadConversations} disabled={loading}>Réessayer</button></div> : loading && !conversations.length ? <p className="empty">Chargement des conversations…</p> : !conversations.length ? <p className="empty">{isStaff ? "Aucune conversation ne vous est affectée." : "Vos échanges avec le support apparaîtront ici."}</p> : conversations.map((conversation) => {
            const client = conversation.participants?.find((participant) => Number(participant.userId) !== Number(user.userId));
            return (
              <button key={conversation.id} className={`conversation-item ${selected?.id === conversation.id ? "selected" : ""}`} onClick={() => openConversation(conversation)}>
                <span className="conversation-item-top"><strong>{conversation.type === "SUPPORT" ? `Ticket #${conversation.ticketId ?? "—"}` : `Produit ${conversation.productId || "—"}`}</strong>{conversation.unreadCount > 0 && <span className="unread-badge">{conversation.unreadCount}</span>}</span>
                <span>{client ? `${client.role} · utilisateur ${client.userId}` : `Conversation #${conversation.id}`}</span>
                <small>{conversation.active ? "Ouverte" : "Fermée"}</small>
              </button>
            );
          })}
        </aside>
        <section className="card conversation-panel">
          {!selected ? <div className="conversation-placeholder"><strong>Sélectionnez une conversation</strong><p>{isStaff ? "Choisissez une conversation pour répondre au client." : "Choisissez une conversation pour consulter vos échanges."}</p></div> : (
            <>
              <header className="conversation-header">
                <div><p className="eyebrow">{selected.type === "SUPPORT" ? "DEMANDE DE SUPPORT" : "CONVERSATION PRODUIT"}</p><h3>{selected.type === "SUPPORT" ? `Ticket #${selected.ticketId ?? "—"}` : `Produit ${selected.productId || "—"}`}</h3></div>
                <span className={`badge ${selected.active ? "success" : ""}`}>{selected.active ? "Ouverte" : "Fermée"}</span>
              </header>
              <div className="message-list" aria-live="polite">
                {!messages.length ? <p className="empty">Aucun message pour le moment.</p> : messages.map((message) => {
                  const own = Number(message.senderId) === Number(user.userId);
                  return <article key={message.id} className={`message-bubble ${own ? "own" : "incoming"}`}><p>{message.contenu}</p><small>{own ? "Vous" : `Utilisateur ${message.senderId}`} · {message.dateEnvoi ? new Date(message.dateEnvoi).toLocaleString("fr-FR") : ""}</small></article>;
                })}
              </div>
              <form className="message-compose" onSubmit={sendMessage}>
                <textarea required aria-label="Votre message" maxLength="2000" rows="3" placeholder={selected.active ? "Écrire une réponse…" : "Cette conversation est fermée"} value={contenu} onChange={(event) => setContenu(event.target.value)} disabled={!selected.active || sending} />
                <button type="submit" disabled={!selected.active || sending || !contenu.trim()}>{sending ? "Envoi…" : "Envoyer"}</button>
              </form>
            </>
          )}
        </section>
      </div>
    </section>
  );
}

const livraisonStatusLabels = {
  EN_PREPARATION: "En préparation",
  EXPEDIEE: "Expédiée",
  EN_TRANSIT: "En transit",
  LIVREE: "Livrée",
  ECHEC: "Échec de livraison",
  ANNULEE: "Annulée",
};

const nextStatutsParStatut = {
  EXPEDIEE: ["EN_TRANSIT", "LIVREE", "ECHEC", "ANNULEE"],
  EN_TRANSIT: ["LIVREE", "ECHEC", "ANNULEE"],
  ECHEC: ["EN_PREPARATION", "EXPEDIEE", "EN_TRANSIT", "LIVREE", "ANNULEE"],
};

function readableError(error) {
  return error?.message || "Une erreur est survenue.";
}

function Livraisons({ user, canShop, canManage, onError, onNavigate }) {
  const [orders, setOrders] = useState([]);
  const [busyOrder, setBusyOrder] = useState(null);
  const [mode, setMode] = useState({});
  const [paymentLinks, setPaymentLinks] = useState({});
  const [transporteurs, setTransporteurs] = useState([]);
  const [transporteurForm, setTransporteurForm] = useState({ nom: "", telephone: "", tarifBase: "" });
  const [staffOrders, setStaffOrders] = useState([]);
  const [staffLoading, setStaffLoading] = useState(false);
  const [managedDelivery, setManagedDelivery] = useState(null);
  const [dispatch, setDispatch] = useState({ transporteurId: "", poids: "1" });
  const [commentaire, setCommentaire] = useState("");
  const [notice, setNotice] = useState("");
  const [cancellingOrder, setCancellingOrder] = useState(null);

  async function loadCustomerOrders() {
    if (!user || !canShop) return;
    try {
      const commandes = await api.commandes();
      const details = await Promise.all(commandes.map(async (commande) => {
        const [paiement, livraison] = await Promise.all([
          api.paiementCommande(commande.id).catch((err) => { if (err.status === 404) return null; throw err; }),
          api.livraisonCommande(commande.id).catch((err) => { if (err.status === 404) return null; throw err; }),
        ]);
        return { ...commande, paiement, livraison };
      }));
      setOrders(details);
      onError("");
    } catch (err) {
      onError(readableError(err));
    }
  }

  async function loadTransporteurs() {
    try {
      setTransporteurs((await api.transporteurs()) || []);
    } catch (err) {
      onError(readableError(err));
    }
  }

  async function loadStaffOrders() {
    setStaffLoading(true);
    try {
      const commandes = await api.toutesCommandes();
      const active = commandes.filter((commande) => !["LIVREE", "ANNULEE"].includes(commande.statut));
      const details = await Promise.all(active.map(async (commande) => {
        try {
          return { ...commande, livraison: await api.livraisonCommande(commande.id) };
        } catch (err) {
          if (err.status === 404) return { ...commande, livraison: null };
          return { ...commande, deliveryError: readableError(err) };
        }
      }));
      setStaffOrders(details.filter((commande) => !["LIVREE", "ANNULEE"].includes(commande.livraison?.statut)));
      onError("");
    } catch (err) {
      onError(readableError(err));
    } finally {
      setStaffLoading(false);
    }
  }

  useEffect(() => {
    if (canShop) loadCustomerOrders();
  }, [user, canShop]);

  useEffect(() => {
    if (canManage) { loadTransporteurs(); loadStaffOrders(); }
  }, [canManage]);

  async function payer(commande, selectedMode) {
    setBusyOrder(commande.id);
    setNotice("");
    try {
      const result = await api.initierPaiement(commande.id, selectedMode);
      if (selectedMode === "EN_LIGNE" && result?.payUrl) {
        const isSimulation = new URL(result.payUrl, window.location.origin).pathname === "/fake-pay";
        setPaymentLinks((current) => ({ ...current, [commande.id]: isSimulation ? null : result.payUrl }));
        setNotice(`Paiement initié (${result.reference}). Après le retour du paiement, cliquez sur « Vérifier le paiement ».`);
      } else {
        setNotice(`Paiement à la livraison enregistré pour la commande #${commande.id}.`);
      }
      await loadCustomerOrders();
    } catch (err) {
      onError(readableError(err));
    } finally {
      setBusyOrder(null);
    }
  }

  async function verifier(commande) {
    setBusyOrder(commande.id);
    try {
      await api.verifierPaiement(commande.id);
      setNotice(`Paiement confirmé. La livraison de la commande #${commande.id} est créée.`);
      await loadCustomerOrders();
    } catch (err) {
      onError(readableError(err));
    } finally {
      setBusyOrder(null);
    }
  }

  async function annuler(commande) {
    if (!window.confirm(`Annuler la commande #${commande.id} ?`)) return;
    setCancellingOrder(commande.id);
    setNotice("");
    try {
      await api.annulerCommande(commande.id);
      setNotice(`Commande #${commande.id} annulée.`);
      await loadCustomerOrders();
    } catch (err) {
      onError(readableError(err));
    } finally {
      setCancellingOrder(null);
    }
  }

  function selectDelivery(delivery) {
    setManagedDelivery(delivery);
    setDispatch({ transporteurId: delivery.transporteur?.id || "", poids: delivery.poids || "1" });
    setCommentaire("");
  }

  async function refreshManaged() {
    if (!managedDelivery) return;
    try {
      setManagedDelivery(await api.livraisonCommande(managedDelivery.orderId));
      await loadStaffOrders();
    } catch (err) {
      onError(readableError(err));
    }
  }

  if (!user) return <p className="empty">Connectez-vous pour consulter vos paiements et livraisons.</p>;

  return (
    <section className="stack delivery-page">
      <div className="delivery-heading">
        <div>
          <p className="eyebrow">SUIVI DE COMMANDE</p>
          <h2>Paiement et livraison</h2>
          <p className="empty">Le paiement crée la livraison; son état se synchronise ensuite avec la commande.</p>
        </div>
        {canShop && <button className="ghost" onClick={loadCustomerOrders}>Actualiser</button>}
      </div>

      {notice && <div className="notice" role="status">{notice}</div>}
      {canShop && (!orders.length ? (
        <article className="card empty-state">
          <strong>Aucune commande à suivre</strong>
          <p>Une livraison apparaît ici après le paiement d’une commande passée depuis le panier.</p>
          <button onClick={() => onNavigate("catalogue")}>Voir le catalogue</button>
        </article>
      ) : (
        <div className="stack">
          {orders.map((commande) => {
            const paiement = commande.paiement;
            const livraison = commande.livraison;
            const peutPayer = !paiement && commande.statut === "CREEE";
            return (
              <article className="card delivery-card" key={commande.id}>
                <div className="delivery-card-head">
                  <div><p className="eyebrow">COMMANDE #{commande.id}</p><h3>{Number(commande.montantTotal).toFixed(2)} TND</h3></div>
                  <span className={`badge ${livraison?.statut === "LIVREE" ? "success" : ""}`}>
                    {livraison ? livraisonStatusLabels[livraison.statut] || livraison.statut : commande.statut}
                  </span>
                </div>
                {(commande.adresse || paiement?.adresse) && <p className="delivery-address">Adresse : {[paiement?.adresse || commande.adresse].filter(Boolean).map((adresse) => [adresse.rue, adresse.codePostal, adresse.ville].filter(Boolean).join(" ")).join("")}</p>}
                {livraison ? (
                  <div className="delivery-details">
                    <p><strong>Livraison #{livraison.id}</strong> · Estimée le {livraison.dateEstimee || "à confirmer"}</p>
                    <p>Suivi : {livraison.numeroSuivi || "en préparation"}{livraison.transporteur?.nom ? ` · ${livraison.transporteur.nom}` : ""}</p>
                    {paiement?.adresse && <p>Adresse : {paiement.adresse.rue}, {paiement.adresse.codePostal} {paiement.adresse.ville}</p>}
                    {paiement && <p>Paiement : {paiement.mode === "SUR_PLACE" ? "à la livraison" : "en ligne"} · {paiement.statut}</p>}
                    {livraison.historique?.length > 0 && (
                      <ol className="timeline">
                        {livraison.historique.map((item, index) => (
                          <li key={`${item.date || item.statut}-${index}`}><strong>{livraisonStatusLabels[item.statut] || item.statut}</strong><span>{item.date ? new Date(item.date).toLocaleString("fr-FR") : ""}</span>{item.commentaire && <small>{item.commentaire}</small>}</li>
                        ))}
                      </ol>
                    )}
                  </div>
                ) : paiement ? (
                  <div className="delivery-details">
                    <p>Paiement {paiement.mode === "SUR_PLACE" ? "à la livraison" : "en ligne"} · {paiement.statut}</p>
                    {paiement.adresse && <p>Adresse : {paiement.adresse.rue}, {paiement.adresse.codePostal} {paiement.adresse.ville}</p>}
                    {paiement.mode === "EN_LIGNE" && paiement.statut === "EN_ATTENTE" && (
                      <div className="row">
                        {paymentLinks[commande.id] ? <a className="button-link" href={paymentLinks[commande.id]} target="_blank" rel="noreferrer">Ouvrir le paiement</a> : <span className="simulation-label">Paiement de démonstration</span>}
                        <button disabled={busyOrder === commande.id} onClick={() => verifier(commande)}>
                          {busyOrder === commande.id ? "Vérification…" : "Vérifier le paiement"}
                        </button>
                      </div>
                    )}
                    {paiement.mode === "SUR_PLACE" && <p>La livraison sera créée dès que le service aura confirmé la commande.</p>}
                  </div>
                ) : (
                  <div className="payment-choice">
                    <label htmlFor={`mode-${commande.id}`}>Mode de paiement</label>
                    <select id={`mode-${commande.id}`} value={mode[commande.id] || "SUR_PLACE"} onChange={(event) => setMode({ ...mode, [commande.id]: event.target.value })}>
                      <option value="SUR_PLACE">À la livraison</option>
                      <option value="EN_LIGNE">En ligne</option>
                    </select>
                    <button disabled={!peutPayer || busyOrder === commande.id} onClick={() => payer(commande, mode[commande.id] || "SUR_PLACE")}>
                      {busyOrder === commande.id ? "Traitement…" : "Payer et créer la livraison"}
                    </button>
                  </div>
                )}
                {["CREEE", "PAYEE"].includes(commande.statut) && (
                  <div className="order-actions">
                    <button className="cancel-order" onClick={() => annuler(commande)} disabled={busyOrder != null || cancellingOrder != null}>
                      {cancellingOrder === commande.id ? "Annulation…" : "Annuler la commande"}
                    </button>
                  </div>
                )}
              </article>
            );
          })}
        </div>
      ))}

      {canManage && (
        <section className="card stack staff-panel">
          <div className="delivery-card-head"><div><p className="eyebrow">ESPACE OPÉRATIONS</p><h2>Commandes à traiter</h2><p className="empty">Commandes en attente de paiement ou livraisons en cours.</p></div><button className="ghost" type="button" onClick={loadStaffOrders} disabled={staffLoading}>{staffLoading ? "Chargement…" : "Actualiser"}</button></div>
          {staffLoading && !staffOrders.length ? <p className="empty">Chargement des commandes…</p> : !staffOrders.length ? <p className="empty">Aucune commande à traiter.</p> : <div className="stack">{staffOrders.map((commande) => (
            <article className="delivery-result stack" key={commande.id}>
              <div className="delivery-card-head"><strong>Commande #{commande.id} · {Number(commande.montantTotal).toFixed(2)} TND</strong><span className="badge">{commande.livraison ? livraisonStatusLabels[commande.livraison.statut] || commande.livraison.statut : commande.statut}</span></div>
              <p>Client #{commande.userId}{commande.adresse && ` · ${[commande.adresse.rue, commande.adresse.codePostal, commande.adresse.ville].filter(Boolean).join(" ")}`}</p>
              {commande.deliveryError ? <p role="alert">Livraison indisponible : {commande.deliveryError}</p> : commande.livraison ? <div><button type="button" onClick={() => selectDelivery(commande.livraison)}>Gérer la livraison</button></div> : <p>Livraison non créée. Le paiement est attendu.</p>}
            </article>
          ))}</div>}
          <form className="row transporteur-form" onSubmit={async (event) => {
            event.preventDefault();
            try {
              await api.creerTransporteur({ ...transporteurForm, tarifBase: Number(transporteurForm.tarifBase) });
              setTransporteurForm({ nom: "", telephone: "", tarifBase: "" });
              await loadTransporteurs();
              setNotice("Transporteur ajouté.");
            } catch (err) { onError(readableError(err)); }
          }}>
            <input required placeholder="Nom du transporteur" value={transporteurForm.nom} onChange={(event) => setTransporteurForm({ ...transporteurForm, nom: event.target.value })} />
            <input placeholder="Téléphone" value={transporteurForm.telephone} onChange={(event) => setTransporteurForm({ ...transporteurForm, telephone: event.target.value })} />
            <input required type="number" min="0" step="0.01" placeholder="Tarif de base (TND)" value={transporteurForm.tarifBase} onChange={(event) => setTransporteurForm({ ...transporteurForm, tarifBase: event.target.value })} />
            <button type="submit">Ajouter le transporteur</button>
          </form>
          {managedDelivery && (
            <article className="delivery-result stack">
              <strong>Livraison #{managedDelivery.id} — commande #{managedDelivery.orderId}</strong>
              <span>Statut : {livraisonStatusLabels[managedDelivery.statut] || managedDelivery.statut}</span>
              {managedDelivery.statut === "EN_PREPARATION" && (
                <form className="row" onSubmit={async (event) => {
                  event.preventDefault();
                  try { await api.expedier(managedDelivery.id, dispatch.transporteurId, dispatch.poids); await refreshManaged(); setNotice("Livraison expédiée et numéro de suivi généré."); }
                  catch (err) { onError(readableError(err)); }
                }}>
                  <select required aria-label="Transporteur" value={dispatch.transporteurId} onChange={(event) => setDispatch({ ...dispatch, transporteurId: event.target.value })}>
                    <option value="">Choisir un transporteur</option>
                    {transporteurs.map((item) => <option key={item.id} value={item.id}>{item.nom} · {Number(item.tarifBase || 0).toFixed(2)} TND</option>)}
                  </select>
                  <input required aria-label="Poids en kilogrammes" type="number" min="0.01" step="0.01" value={dispatch.poids} onChange={(event) => setDispatch({ ...dispatch, poids: event.target.value })} />
                  <button type="submit" disabled={!transporteurs.length}>Expédier</button>
                </form>
              )}
              {!["LIVREE", "ANNULEE"].includes(managedDelivery.statut) && managedDelivery.statut !== "EN_PREPARATION" && (
                <form className="row" onSubmit={async (event) => {
                  event.preventDefault();
                  try { await api.changerStatutLivraison(managedDelivery.id, dispatch.nextStatus, commentaire); await refreshManaged(); setNotice("Statut de livraison mis à jour."); }
                  catch (err) { onError(readableError(err)); }
                }}>
                  <select required aria-label="Nouveau statut" value={dispatch.nextStatus || ""} onChange={(event) => setDispatch({ ...dispatch, nextStatus: event.target.value })}>
                    <option value="">Nouveau statut</option>
                    {(nextStatutsParStatut[managedDelivery.statut] || []).map((item) => <option key={item} value={item}>{livraisonStatusLabels[item]}</option>)}
                  </select>
                  <input placeholder="Commentaire (facultatif)" value={commentaire} onChange={(event) => setCommentaire(event.target.value)} />
                  <button type="submit">Mettre à jour</button>
                </form>
              )}
              {managedDelivery.numeroSuivi && <p>Numéro de suivi : <strong>{managedDelivery.numeroSuivi}</strong></p>}
            </article>
          )}
          <div>
            <h3>Transporteurs disponibles</h3>
            {transporteurs.length ? <ul className="transporteur-list">{transporteurs.map((item) => <li key={item.id}><strong>{item.nom}</strong><span>{item.telephone || "Téléphone non renseigné"} · {Number(item.tarifBase || 0).toFixed(2)} TND</span></li>)}</ul> : <p className="empty">Aucun transporteur enregistré.</p>}
          </div>
        </section>
      )}
    </section>
  );
}

function Catalogue({ user, canShop, canSell, onError, onAdded }) {
  const [produits, setProduits] = useState([]);
  const [images, setImages] = useState({});
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState("ALL");
  const [query, setQuery] = useState("");
  const [cartQuantities, setCartQuantities] = useState({});
  const [busyStockId, setBusyStockId] = useState(null);
  const [photo, setPhoto] = useState(null);
  const [categorie, setCategorie] = useState({ nom: "", description: "" });
  const [produit, setProduit] = useState({
    nom: "",
    description: "",
    prix: 10,
    quantiteStock: 20,
    seuilMin: 2,
    categorieId: "",
  });

  async function load(nom) {
    try {
      const [items, cats] = await Promise.all([
        nom ? api.rechercher(nom) : api.produits(),
        api.categories(),
      ]);
      setProduits(items || []);
      setCategories(cats || []);
      const productImages = await Promise.all((items || []).map(async (item) => {
        try {
          const result = await api.imagesProduit(item.idProduit);
          return [item.idProduit, result?.[0]?.url || ""];
        } catch {
          return [item.idProduit, ""];
        }
      }));
      setImages(Object.fromEntries(productImages));
      onError("");
    } catch (err) {
      onError(err.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  function getCartQty(item) {
    const max = Math.max(1, Number(item.quantiteStock || 1));
    const current = Number(cartQuantities[item.idProduit] || 1);
    return Math.min(max, Math.max(1, current));
  }

  function changeCartQty(item, delta) {
    const max = Math.max(1, Number(item.quantiteStock || 1));
    setCartQuantities((prev) => {
      const current = Number(prev[item.idProduit] || 1);
      const next = Math.min(max, Math.max(1, current + delta));
      return { ...prev, [item.idProduit]: next };
    });
  }

  async function addToCart(item) {
    if (!user) {
      login();
      return;
    }
    if (!canShop) {
      onError("Seul un compte Client peut ajouter des articles au panier.");
      return;
    }
    const qty = getCartQty(item);
    try {
      await api.ajouterAuPanier(item.idProduit, qty);
      onAdded();
    } catch (err) {
      onError(err.message);
    }
  }

  async function adjustStock(item, delta) {
    if (delta < 0 && Number(item.quantiteStock || 0) <= 0) return;
    setBusyStockId(item.idProduit);
    try {
      const updated = await api.ajouterStock(item.idProduit, delta);
      setProduits((prev) =>
        prev.map((current) =>
          current.idProduit === item.idProduit
            ? { ...current, quantiteStock: updated?.quantiteStock ?? Math.max(0, Number(current.quantiteStock || 0) + delta) }
            : current
        )
      );
      onError("");
    } catch (err) {
      onError(readableError(err));
    } finally {
      setBusyStockId(null);
    }
  }

  const produitsAffiches = produitsSansDoublons(produits).filter(
    (item) => canSell || Number(item.quantiteStock || 0) > 0
  );

  const categoryById = new Map(categories.map((cat) => [String(cat.idCategorie), cat]));

  const sectionsMap = new Map();
  for (const cat of categories) {
    sectionsMap.set(String(cat.idCategorie), {
      id: String(cat.idCategorie),
      nom: cat.nom,
      description: cat.description || "",
      items: [],
    });
  }
  for (const item of produitsAffiches) {
    const key = item.categorieId != null && categoryById.has(String(item.categorieId))
      ? String(item.categorieId)
      : "__autres__";
    if (!sectionsMap.has(key)) {
      sectionsMap.set(key, {
        id: key,
        nom: "Autres",
        description: "",
        items: [],
      });
    }
    sectionsMap.get(key).items.push(item);
  }

  const allSections = [...sectionsMap.values()].filter((section) => section.items.length > 0);
  const visibleSections = selectedCategory === "ALL"
    ? allSections
    : allSections.filter((section) => section.id === selectedCategory);

  useEffect(() => {
    if (selectedCategory !== "ALL" && !allSections.some((section) => section.id === selectedCategory)) {
      setSelectedCategory("ALL");
    }
  }, [produits, categories, selectedCategory]);

  return (
    <>
      <div className="catalogue-heading"><div><p className="eyebrow">DÉCOUVRIR</p><h2>Catalogue</h2><p>Parcourez les articles disponibles.</p></div></div>
      <form
        className="row catalogue-search"
        onSubmit={(event) => {
          event.preventDefault();
          load(query.trim());
        }}
      >
        <input
          aria-label="Rechercher un produit"
          placeholder="Rechercher un produit"
          value={query}
          onChange={(event) => setQuery(event.target.value)}
        />
        <button type="submit">Rechercher</button>
        {query.trim() && (
          <button
            type="button"
            className="ghost"
            onClick={() => {
              setQuery("");
              load("");
            }}
          >
            Réinitialiser
          </button>
        )}
      </form>

      {allSections.length > 0 && (
        <nav className="category-filter" aria-label="Filtrer par catégorie">
          <button
            type="button"
            className={`category-pill ${selectedCategory === "ALL" ? "active" : ""}`}
            onClick={() => setSelectedCategory("ALL")}
          >
            Toutes <span>({produitsAffiches.length})</span>
          </button>
          {allSections.map((section) => (
            <button
              key={section.id}
              type="button"
              className={`category-pill ${selectedCategory === section.id ? "active" : ""}`}
              onClick={() => setSelectedCategory(section.id)}
            >
              {section.nom} <span>({section.items.length})</span>
            </button>
          ))}
        </nav>
      )}

      {visibleSections.length === 0 ? (
        <p className="empty">
          Aucun produit pour le moment.{canSell ? " Vous pouvez en ajouter ci-dessous." : ""}
        </p>
      ) : (
        <div className="stack category-sections">
          {visibleSections.map((section) => (
            <section className="stack category-section" key={section.id}>
              <div className="category-heading">
                <div>
                  <h2>{section.nom}</h2>
                  {section.description && <p className="empty">{section.description}</p>}
                </div>
                <span className="badge category-count">
                  {section.items.length} article{section.items.length > 1 ? "s" : ""}
                </span>
              </div>

              <div className="grid">
                {section.items.map((item) => {
                  const stock = Number(item.quantiteStock || 0);
                  const isOwner = canSell && item.vendeurId != null && Number(item.vendeurId) === Number(user?.userId);
                  const cartQty = getCartQty(item);
                  const isBusy = busyStockId === item.idProduit;

                  return (
                    <article className="card stack product-card" key={item.idProduit}>
                      {images[item.idProduit] && (
                        <img className="product-photo" src={images[item.idProduit]} alt={item.nom} loading="lazy" />
                      )}
                      <div className="product-card-meta">
                        <span className="product-category-tag">{section.nom}</span>
                        {stock === 0 && <span className="badge duplicate-badge">Rupture</span>}
                      </div>
                      <strong>{item.nom}</strong>
                      <span className="product-desc">{item.description}</span>
                      <span className="price">{Number(item.prix).toFixed(2)} TND</span>

                      {isOwner ? (
                        <div className="qty-control-row">
                          <span className="qty-label">Stock</span>
                          <div className="qty-stepper" aria-label={`Ajuster le stock de ${item.nom}`}>
                            <button
                              type="button"
                              className="ghost qty-btn"
                              aria-label={`Diminuer le stock de ${item.nom}`}
                              disabled={isBusy || stock <= 0}
                              onClick={() => adjustStock(item, -1)}
                            >
                              −
                            </button>
                            <strong className="qty-value">{stock}</strong>
                            <button
                              type="button"
                              className="qty-btn"
                              aria-label={`Augmenter le stock de ${item.nom}`}
                              disabled={isBusy}
                              onClick={() => adjustStock(item, 1)}
                            >
                              +
                            </button>
                          </div>
                        </div>
                      ) : (
                        <span>Stock : {stock}</span>
                      )}

                      {canShop && (
                        <div className="cart-add-row">
                          <div className="qty-stepper" aria-label={`Quantité pour ${item.nom}`}>
                            <button
                              type="button"
                              className="ghost qty-btn"
                              aria-label={`Réduire la quantité de ${item.nom}`}
                              disabled={cartQty <= 1}
                              onClick={() => changeCartQty(item, -1)}
                            >
                              −
                            </button>
                            <strong className="qty-value">{cartQty}</strong>
                            <button
                              type="button"
                              className="ghost qty-btn"
                              aria-label={`Augmenter la quantité de ${item.nom}`}
                              disabled={cartQty >= stock}
                              onClick={() => changeCartQty(item, 1)}
                            >
                              +
                            </button>
                          </div>
                          <button className="cart-add-btn" onClick={() => addToCart(item)}>
                            Ajouter au panier
                          </button>
                        </div>
                      )}
                    </article>
                  );
                })}
              </div>
            </section>
          ))}
        </div>
      )}

      {canSell && (
        <section className="card stack">
          <h2>Ajouter au catalogue</h2>
          <form
            className="row"
            onSubmit={async (event) => {
              event.preventDefault();
              try {
                await api.ajouterCategorie(categorie);
                setCategorie({ nom: "", description: "" });
                await load(query.trim());
              } catch (err) {
                onError(err.message);
              }
            }}
          >
            <input
              required
              placeholder="Catégorie"
              value={categorie.nom}
              onChange={(event) => setCategorie({ ...categorie, nom: event.target.value })}
            />
            <input
              placeholder="Description"
              value={categorie.description}
              onChange={(event) => setCategorie({ ...categorie, description: event.target.value })}
            />
            <button type="submit">Créer la catégorie</button>
          </form>
          <form
            className="row"
            onSubmit={async (event) => {
              event.preventDefault();
              try {
                const created = await api.ajouterProduit({
                  ...produit,
                  prix: Number(produit.prix),
                  quantiteStock: Number(produit.quantiteStock),
                  seuilMin: Number(produit.seuilMin),
                });
                if (photo) {
                  try {
                    await api.ajouterImageProduit(created.idProduit, { url: photo.data, nomFichier: photo.name });
                  } catch (err) {
                    onError(`Produit créé, mais la photo n’a pas été enregistrée : ${err.message}`);
                    await load(query.trim());
                    return;
                  }
                }
                setPhoto(null);
                await load(query.trim());
              } catch (err) {
                onError(err.message);
              }
            }}
          >
            <input
              required
              placeholder="Nom"
              value={produit.nom}
              onChange={(event) => setProduit({ ...produit, nom: event.target.value })}
            />
            <input
              placeholder="Description"
              value={produit.description}
              onChange={(event) => setProduit({ ...produit, description: event.target.value })}
            />
            <input
              type="number"
              min="0"
              step="0.01"
              value={produit.prix}
              onChange={(event) => setProduit({ ...produit, prix: event.target.value })}
            />
            <select
              required
              value={produit.categorieId}
              onChange={(event) => setProduit({ ...produit, categorieId: event.target.value })}
            >
              <option value="">Catégorie</option>
              {categories.map((item) => (
                <option key={item.idCategorie} value={item.idCategorie}>
                  {item.nom}
                </option>
              ))}
            </select>
            <label className="product-photo-picker">
              Photo du produit (facultative)
              <input
                type="file"
                accept="image/*"
                onChange={(event) => {
                  const file = event.target.files?.[0];
                  if (!file) return;
                  if (!file.type.startsWith("image/")) {
                    onError("Sélectionnez un fichier image.");
                    event.target.value = "";
                    return;
                  }
                  if (file.size > 5 * 1024 * 1024) {
                    onError("La photo doit faire 5 Mo maximum.");
                    event.target.value = "";
                    return;
                  }
                  const reader = new FileReader();
                  reader.onload = () => setPhoto({ name: file.name, data: reader.result });
                  reader.onerror = () => onError("Impossible de lire cette image.");
                  reader.readAsDataURL(file);
                }}
              />
            </label>
            {photo && <img className="product-photo-preview" src={photo.data} alt={`Aperçu de ${photo.name}`} />}
            <button type="submit">Publier</button>
          </form>
        </section>
      )}
    </>
  );
}

function Caisse({ user, onError }) {
  const [produits, setProduits] = useState([]);
  const [gains, setGains] = useState([]);
  const [quantites, setQuantites] = useState({});
  const [busyId, setBusyId] = useState(null);
  const [notice, setNotice] = useState("");

  async function load() {
    try {
      const items = await api.produitsVendeur();
      const owned = items || [];
      const ventes = await api.gainsVendeur();
      setProduits(owned);
      setGains(ventes || []);
      onError("");
    } catch (err) {
      onError(readableError(err));
    }
  }

  useEffect(() => { load(); }, [user]);

  async function changerStock(produit, direction) {
    const quantite = Math.max(1, Number(quantites[produit.idProduit] || 1));
    if (direction < 0 && quantite > Number(produit.quantiteStock || 0)) {
      onError("La quantité à retirer dépasse le stock disponible.");
      return;
    }
    setBusyId(produit.idProduit);
    try {
      await api.ajouterStock(produit.idProduit, direction * quantite);
      setNotice(direction < 0 ? `${quantite} article(s) retiré(s) du stock.` : `${quantite} article(s) ajouté(s) au stock.`);
      await load();
    } catch (err) {
      onError(readableError(err));
    } finally {
      setBusyId(null);
    }
  }

  async function supprimer(produit) {
    if (!window.confirm(`Supprimer « ${produit.nom} » et ses photos, avis et commentaires ?`)) return;
    setBusyId(produit.idProduit);
    try {
      await api.supprimerProduit(produit.idProduit);
      setNotice(`Article « ${produit.nom} » supprimé.`);
      await load();
    } catch (err) {
      onError(readableError(err));
    } finally {
      setBusyId(null);
    }
  }

  async function rattacher(produit) {
    setBusyId(produit.idProduit);
    try {
      await api.rattacherProduitVendeur(produit.idProduit);
      setNotice(`Article « ${produit.nom} » rattaché à votre caisse.`);
      await load();
    } catch (err) {
      onError(readableError(err));
    } finally {
      setBusyId(null);
    }
  }

  const chiffreAffaires = gains.reduce((sum, item) => sum + Number(item.chiffreAffaires || 0), 0);
  const ventesTotales = gains.reduce((sum, item) => sum + Number(item.quantiteVendue || 0), 0);
  const valeurStock = produits.reduce((sum, item) => sum + Number(item.prix || 0) * Number(item.quantiteStock || 0), 0);
  const doublons = produits.reduce((map, item) => map.set(cleProduit(item), (map.get(cleProduit(item)) || 0) + 1), new Map());

  return (
    <section className="stack seller-cash">
      <div className="delivery-heading">
        <div><p className="eyebrow">ESPACE VENDEUR</p><h2>Ma caisse</h2><p className="empty">Chiffre d’affaires calculé sur les commandes payées, expédiées et livrées.</p></div>
        <button className="ghost" onClick={load} disabled={busyId != null}>Actualiser</button>
      </div>
      {notice && <div className="notice" role="status">{notice}</div>}
      <section className="seller-summary">
        <article className="card"><span>Chiffre d’affaires</span><strong>{chiffreAffaires.toFixed(2)} TND</strong></article>
        <article className="card"><span>Articles vendus</span><strong>{ventesTotales}</strong></article>
        <article className="card"><span>Valeur du stock</span><strong>{valeurStock.toFixed(2)} TND</strong></article>
      </section>
      <div className="delivery-heading"><h2>Mes articles</h2><span>{produits.length} article(s)</span></div>
      {!produits.length ? <p className="empty">Aucun article n’est encore rattaché à ce compte vendeur.</p> : (
        <section className="stack">
          {produits.map((produit) => (
            <article className="card seller-product" key={produit.idProduit}>
              <div className="seller-product-info">
                <strong>{produit.nom}</strong>
                <span>{Number(produit.prix || 0).toFixed(2)} TND · Stock : {Number(produit.quantiteStock || 0)}</span>
                {Number(produit.quantiteStock || 0) === 0 && <span className="badge">Masqué du catalogue client</span>}
                {(doublons.get(cleProduit(produit)) || 0) > 1 && <span className="badge duplicate-badge">Doublon détecté</span>}
              </div>
              {produit.vendeurId == null ? (
                <button className="ghost" disabled={busyId != null} onClick={() => rattacher(produit)}>Rattacher à ma caisse</button>
              ) : (
                <div className="seller-stock-controls">
                  <label>Quantité <input aria-label={`Quantité pour ${produit.nom}`} type="number" min="1" value={quantites[produit.idProduit] || 1} onChange={(event) => setQuantites({ ...quantites, [produit.idProduit]: event.target.value })} /></label>
                  <button className="ghost" disabled={busyId != null || Number(produit.quantiteStock || 0) === 0} onClick={() => changerStock(produit, -1)}>Diminuer le stock</button>
                  <button disabled={busyId != null} onClick={() => changerStock(produit, 1)}>Ajouter au stock</button>
                  <button className="cancel-order" disabled={busyId != null} onClick={() => supprimer(produit)}>Supprimer</button>
                </div>
              )}
            </article>
          ))}
        </section>
      )}
    </section>
  );
}

function Panier({ user, onError, onOrdered }) {
  const [panier, setPanier] = useState(null);
  const [adresse, setAdresse] = useState(emptyAdresse);

  async function load() {
    if (!user) return;
    try {
      setPanier(await api.panier());
      onError("");
    } catch (err) {
      onError(err.message);
    }
  }

  useEffect(() => {
    load();
  }, [user]);

  if (!user) return <p className="empty">Connectez-vous pour voir votre panier. Compte démo : client1 / client1</p>;

  return (
    <section className="stack">
      {!panier?.lignes?.length ? (
        <p className="empty">Votre panier est vide.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Produit</th>
              <th>Qté</th>
              <th>Prix</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {panier.lignes.map((ligne) => (
              <tr key={ligne.id}>
                <td>{ligne.produitId}</td>
                <td>{ligne.quantite}</td>
                <td>{Number(ligne.sousTotal).toFixed(2)} TND</td>
                <td>
                  <button
                    className="ghost"
                    onClick={async () => {
                      try {
                        setPanier(await api.retirerLigne(ligne.id));
                      } catch (err) {
                        onError(err.message);
                      }
                    }}
                  >
                    Retirer
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <strong>Total : {Number(panier?.total || 0).toFixed(2)} TND</strong>
      <form
        className="card stack"
        onSubmit={async (event) => {
          event.preventDefault();
          try {
            await api.passerCommande(adresse);
            setAdresse(emptyAdresse);
            onOrdered();
          } catch (err) {
            onError(err.message);
          }
        }}
      >
        <h2>Adresse de livraison</h2>
        {Object.keys(emptyAdresse).map((field) => (
          <input
            key={field}
            required
            placeholder={field}
            value={adresse[field]}
            onChange={(event) => setAdresse({ ...adresse, [field]: event.target.value })}
          />
        ))}
        <button type="submit" disabled={!panier?.lignes?.length}>
          Passer la commande
        </button>
      </form>
    </section>
  );
}

function Commandes({ user, onError, onNavigate }) {
  if (!user) return <p className="empty">Connectez-vous pour voir vos commandes.</p>;
  return (
    <section className="stack">
      <div className="delivery-heading">
        <div><p className="eyebrow">SUIVI CLIENT</p><h2>Mes commandes</h2></div>
      </div>
      <Livraisons user={user} canShop canManage={false} onError={onError} onNavigate={onNavigate} />
    </section>
  );
}
