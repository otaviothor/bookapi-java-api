const tokenKey = "reading-shelf-token";
const notice = document.querySelector("#notice");
let currentUser;
let bookSearchQuery = "";
let bookSearchPage = 0;
let relationshipStatusByReader = new Map();

const byId = (id) => document.getElementById(id);
const formValues = (form) => Object.fromEntries(new FormData(form).entries());

const messages = {
  en: {
    pageTitle: "Book API — Reading Shelf",
    tagline: "A quiet place for your reading life",
    languageLabel: "Language",
    authEyebrow: "YOUR NEXT CHAPTER",
    authTitle: "Keep your reading close.",
    authIntro: "Track what you're reading, find fellow readers, and share your shelf on your terms.",
    loginTitle: "Welcome back",
    registerTitle: "Start your shelf",
    nameLabel: "Name",
    displayName: "Display name",
    emailLabel: "Email",
    passwordLabel: "Password",
    loginSubmit: "Sign in",
    registerSubmit: "Create account",
    appEyebrow: "YOUR READING SPACE",
    welcomeName: "Hello, {name}",
    logout: "Sign out",
    profileTitle: "Your profile",
    saveName: "Save name",
    changePassword: "Change password",
    currentPassword: "Current password",
    newPassword: "New password",
    updatePassword: "Update password",
    findBook: "Find a book",
    bookSearchLabel: "Title or author",
    bookSearchPlaceholder: "Search, or leave blank to browse",
    search: "Search",
    previousPage: "Previous",
    nextPage: "Next",
    pageLabel: "Page {page} of {totalPages}",
    bookPaginationLabel: "Book search pages",
    addMissingBook: "Add a missing book",
    titleLabel: "Title",
    authorLabel: "Author",
    descriptionLabel: "Description",
    coverUrlLabel: "Cover image URL",
    coverUrlPlaceholder: "https://...",
    addBook: "Add book",
    yourShelfEyebrow: "JUST FOR YOU",
    yourShelf: "Your shelf",
    filterShelf: "Filter shelf by reading status",
    allStatuses: "All statuses",
    status_WANT_TO_READ: "Want to read",
    status_READING: "Reading",
    status_READ: "Read",
    status_DID_NOT_FINISH: "Did not finish",
    refresh: "Refresh",
    remove: "Remove",
    addToShelf: "Add to shelf",
    findReaders: "Find readers",
    readerSearchLabel: "Display name",
    readerSearchPlaceholder: "Search readers",
    find: "Find",
    friendRequests: "Friend requests",
    incoming: "Incoming",
    outgoing: "Outgoing",
    yourFriends: "Your friends",
    sharedWithYou: "SHARED WITH YOU",
    close: "Close",
    ratingLabel: "Rating",
    noRating: "No rating",
    reviewLabel: "Review",
    saveReview: "Save review",
    delete: "Delete",
    addReview: "Add review",
    viewReview: "View review",
    closeReview: "Close review",
    noReviewYet: "No review yet.",
    footer: "Reading is better when it's yours to share.",
    coverUnavailable: "Cover unavailable",
    emptyShelf: "No books here yet.",
    noMatchingBooks: "No matching books.",
    noReadersFound: "No other readers found.",
    noIncoming: "No incoming requests.",
    noOutgoing: "No outgoing requests.",
    noFriends: "No friends yet.",
    alreadyFriends: "Already friends",
    requestReceived: "Request received",
    removeFriend: "Remove friend",
    readerNumber: "Reader #{id}",
    wantsToConnect: "Wants to connect",
    requestPending: "Request pending",
    friendShelfTitle: "{name}'s shelf",
    visibility_PRIVATE: "private",
    visibility_FRIENDS: "friends only",
    visibility_PUBLIC: "public",
    accept: "Accept",
    decline: "Decline",
    cancel: "Cancel",
    viewShelf: "View shelf",
    sendRequest: "Send request",
    edit: "Edit",
    reviewSummary: "Rating: {rating}{content}",
    notRated: "not rated",
    signOutNotice: "You have signed out.",
    nameUpdated: "Display name updated.",
    passwordUpdated: "Password updated.",
    bookAddedToShelf: "Book added to your private shelf.",
    bookAddedToCatalog: "Book added to the catalog and your private shelf.",
    shelfUpdated: "Shelf entry updated.",
    bookRemoved: "Book removed from your shelf.",
    shelfRefreshed: "Shelf refreshed.",
    friendRequestAccepted: "Friend request accepted.",
    friendRequestDeclined: "Friend request declined.",
    friendRequestCancelled: "Friend request cancelled.",
    friendRemoved: "Friendship ended.",
    friendRequestSent: "Friend request sent.",
    reviewSaved: "Review saved.",
    reviewDeleted: "Review deleted.",
    errorValidation: "Request validation failed",
    errorBadRequest: "Request contains invalid or missing values",
    errorEmailExists: "An account with this email already exists",
    errorLogin: "Invalid email or password",
    errorPassword: "Current password is incorrect",
    errorDuplicateBook: "A matching book already exists",
    errorBookOnShelf: "Book is already on this shelf",
    errorBookNotFound: "Book not found",
    errorUserNotFound: "User not found",
    errorReaderNotFound: "Reader not found",
    errorFriendshipExists: "A friendship or request already exists",
    errorSelfRequest: "You cannot send a friend request to yourself",
    errorRequestNotPending: "Friend request is no longer pending",
    errorFriendRequestNotFound: "Friend request not found",
    errorFriendshipNotFound: "Friendship not found",
    errorReviewExists: "A review already exists for this shelf entry",
    errorReviewNotFound: "Review not found",
    errorShelfNotFound: "Shelf entry not found",
    errorPaging: "Page must be non-negative and size between 1 and 100",
    errorSortField: "Unsupported sort field",
    errorSortDirection: "Sort direction must be asc or desc",
    errorReaderQuery: "Search query must contain at least 2 characters",
    errorShelfUpdate: "Provide a status or visibility to update",
    errorReviewContent: "A review needs a rating or written content",
    requestFailed: "Request failed ({status})",
    coverAlt: "Cover of {title}"
  },
  "pt-BR": {
    pageTitle: "Book API — Estante de Leituras",
    tagline: "Um espaço tranquilo para sua vida de leitura",
    languageLabel: "Idioma",
    authEyebrow: "SEU PRÓXIMO CAPÍTULO",
    authTitle: "Tenha suas leituras sempre por perto.",
    authIntro: "Acompanhe suas leituras, encontre outros leitores e compartilhe sua estante como preferir.",
    loginTitle: "Boas-vindas de volta",
    registerTitle: "Crie sua estante",
    nameLabel: "Nome",
    displayName: "Nome de exibição",
    emailLabel: "E-mail",
    passwordLabel: "Senha",
    loginSubmit: "Entrar",
    registerSubmit: "Criar conta",
    appEyebrow: "SEU ESPAÇO DE LEITURA",
    welcomeName: "Olá, {name}",
    logout: "Sair",
    profileTitle: "Seu perfil",
    saveName: "Salvar nome",
    changePassword: "Alterar senha",
    currentPassword: "Senha atual",
    newPassword: "Nova senha",
    updatePassword: "Atualizar senha",
    findBook: "Encontrar um livro",
    bookSearchLabel: "Título ou autor",
    bookSearchPlaceholder: "Pesquise ou deixe vazio para ver todos",
    search: "Pesquisar",
    previousPage: "Anterior",
    nextPage: "Próxima",
    pageLabel: "Página {page} de {totalPages}",
    bookPaginationLabel: "Páginas da pesquisa de livros",
    addMissingBook: "Adicionar um livro que não está no catálogo",
    titleLabel: "Título",
    authorLabel: "Autor",
    descriptionLabel: "Descrição",
    coverUrlLabel: "Endereço da imagem da capa",
    coverUrlPlaceholder: "https://...",
    addBook: "Adicionar livro",
    yourShelfEyebrow: "SÓ PARA VOCÊ",
    yourShelf: "Sua estante",
    filterShelf: "Filtrar estante por status de leitura",
    allStatuses: "Todos os status",
    status_WANT_TO_READ: "Quero ler",
    status_READING: "Lendo",
    status_READ: "Lido",
    status_DID_NOT_FINISH: "Abandonei",
    refresh: "Atualizar",
    remove: "Remover",
    addToShelf: "Adicionar à estante",
    findReaders: "Encontrar leitores",
    readerSearchLabel: "Nome de exibição",
    readerSearchPlaceholder: "Pesquisar leitores",
    find: "Buscar",
    friendRequests: "Solicitações de amizade",
    incoming: "Recebidas",
    outgoing: "Enviadas",
    yourFriends: "Seus amigos",
    sharedWithYou: "COMPARTILHADO COM VOCÊ",
    close: "Fechar",
    ratingLabel: "Nota",
    noRating: "Sem nota",
    reviewLabel: "Resenha",
    saveReview: "Salvar resenha",
    delete: "Excluir",
    addReview: "Adicionar resenha",
    viewReview: "Ver resenha",
    closeReview: "Fechar resenha",
    noReviewYet: "Ainda não há resenha.",
    footer: "Ler é melhor quando você pode compartilhar.",
    coverUnavailable: "Capa indisponível",
    emptyShelf: "Ainda não há livros aqui.",
    noMatchingBooks: "Nenhum livro encontrado.",
    noReadersFound: "Nenhum outro leitor encontrado.",
    noIncoming: "Nenhuma solicitação recebida.",
    noOutgoing: "Nenhuma solicitação enviada.",
    noFriends: "Você ainda não tem amigos.",
    alreadyFriends: "Já são amigos",
    requestReceived: "Solicitação recebida",
    removeFriend: "Desfazer amizade",
    readerNumber: "Leitor #{id}",
    wantsToConnect: "Quer adicionar você",
    requestPending: "Solicitação pendente",
    friendShelfTitle: "Estante de {name}",
    visibility_PRIVATE: "privada",
    visibility_FRIENDS: "somente amigos",
    visibility_PUBLIC: "pública",
    accept: "Aceitar",
    decline: "Recusar",
    cancel: "Cancelar",
    viewShelf: "Ver estante",
    sendRequest: "Enviar solicitação",
    edit: "Editar",
    reviewSummary: "Nota: {rating}{content}",
    notRated: "sem nota",
    signOutNotice: "Você saiu da sua conta.",
    nameUpdated: "Nome atualizado.",
    passwordUpdated: "Senha atualizada.",
    bookAddedToShelf: "Livro adicionado à sua estante privada.",
    bookAddedToCatalog: "Livro adicionado ao catálogo e à sua estante privada.",
    shelfUpdated: "Estante atualizada.",
    bookRemoved: "Livro removido da sua estante.",
    shelfRefreshed: "Estante atualizada.",
    friendRequestAccepted: "Solicitação de amizade aceita.",
    friendRequestDeclined: "Solicitação de amizade recusada.",
    friendRequestCancelled: "Solicitação de amizade cancelada.",
    friendRemoved: "Amizade desfeita.",
    friendRequestSent: "Solicitação de amizade enviada.",
    reviewSaved: "Resenha salva.",
    reviewDeleted: "Resenha excluída.",
    errorValidation: "Não foi possível validar os dados enviados",
    errorBadRequest: "A solicitação contém valores inválidos ou ausentes",
    errorEmailExists: "Já existe uma conta com este e-mail",
    errorLogin: "E-mail ou senha inválidos",
    errorPassword: "A senha atual está incorreta",
    errorDuplicateBook: "Já existe um livro com este título e autor",
    errorBookOnShelf: "Este livro já está na sua estante",
    errorBookNotFound: "Livro não encontrado",
    errorUserNotFound: "Usuário não encontrado",
    errorReaderNotFound: "Leitor não encontrado",
    errorFriendshipExists: "Já existe uma solicitação ou amizade",
    errorSelfRequest: "Você não pode enviar uma solicitação para si mesmo",
    errorRequestNotPending: "Esta solicitação não está mais pendente",
    errorFriendRequestNotFound: "Solicitação de amizade não encontrada",
    errorFriendshipNotFound: "Amizade não encontrada",
    errorReviewExists: "Já existe uma resenha para este livro na estante",
    errorReviewNotFound: "Resenha não encontrada",
    errorShelfNotFound: "Item da estante não encontrado",
    errorPaging: "A página deve ser não negativa e o tamanho deve estar entre 1 e 100",
    errorSortField: "Campo de ordenação não permitido",
    errorSortDirection: "A ordenação deve ser crescente ou decrescente",
    errorReaderQuery: "A pesquisa deve ter pelo menos 2 caracteres",
    errorShelfUpdate: "Informe um status ou uma visibilidade para atualizar",
    errorReviewContent: "A resenha precisa de uma nota ou de um texto",
    requestFailed: "A solicitação falhou ({status})",
    coverAlt: "Capa de {title}"
  }
};

const errorMessageKeys = {
  "Request validation failed": "errorValidation",
  "Request contains invalid or missing values": "errorBadRequest",
  "An account with this email already exists": "errorEmailExists",
  "Invalid email or password": "errorLogin",
  "Current password is incorrect": "errorPassword",
  "A matching book already exists": "errorDuplicateBook",
  "Book is already on this shelf": "errorBookOnShelf",
  "Book not found": "errorBookNotFound",
  "User not found": "errorUserNotFound",
  "Reader not found": "errorReaderNotFound",
  "A friendship or request already exists": "errorFriendshipExists",
  "You cannot send a friend request to yourself": "errorSelfRequest",
  "Friend request is no longer pending": "errorRequestNotPending",
  "Friend request not found": "errorFriendRequestNotFound",
  "Friendship not found": "errorFriendshipNotFound",
  "A review already exists for this shelf entry": "errorReviewExists",
  "Review not found": "errorReviewNotFound",
  "Shelf entry not found": "errorShelfNotFound",
  "Page must be non-negative and size between 1 and 100": "errorPaging",
  "Unsupported sort field": "errorSortField",
  "Sort direction must be asc or desc": "errorSortDirection",
  "Search query must contain at least 2 characters": "errorReaderQuery",
  "Provide a status or visibility to update": "errorShelfUpdate",
  "A review needs a rating or written content": "errorReviewContent"
};
const languageKey = "reading-shelf-language";
const currentLanguage = localStorage.getItem(languageKey) === "pt-BR" ? "pt-BR" : "en";

function t(key, values = {}) {
  let message = messages[currentLanguage][key] || messages.en[key] || key;
  for (const [name, value] of Object.entries(values)) {
    message = message.replaceAll(`{${name}}`, String(value));
  }
  return message;
}

function applyStaticTranslations() {
  document.documentElement.lang = currentLanguage;
  document.title = t("pageTitle");
  byId("language-select").value = currentLanguage;
  document.querySelectorAll("[data-i18n]").forEach((node) => {
    node.textContent = t(node.dataset.i18n);
  });
  document.querySelectorAll("[data-i18n-placeholder]").forEach((node) => {
    node.placeholder = t(node.dataset.i18nPlaceholder);
  });
  document.querySelectorAll("[data-i18n-aria-label]").forEach((node) => {
    node.setAttribute("aria-label", t(node.dataset.i18nAriaLabel));
  });
}

function showNotice(message, error = false) {
  if (error && errorMessageKeys[message]) message = t(errorMessageKeys[message]);
  notice.textContent = message;
  notice.classList.toggle("error", error);
  notice.classList.toggle("visible", Boolean(message));
}

applyStaticTranslations();
byId("language-select").addEventListener("change", (event) => {
  localStorage.setItem(languageKey, event.currentTarget.value);
  window.location.reload();
});

async function api(path, options = {}) {
  const headers = new Headers(options.headers || {});
  const token = sessionStorage.getItem(tokenKey);
  if (token) headers.set("Authorization", `Bearer ${token}`);
  if (options.body !== undefined) headers.set("Content-Type", "application/json");
  const response = await fetch(path, { ...options, headers });
  if (response.status === 204) return null;
  const contentType = response.headers.get("content-type") || "";
  const payload = contentType.includes("json") ? await response.json() : await response.text();
  if (!response.ok) {
    const message = typeof payload === "object"
      ? payload.detail || payload.message || payload.title || t("requestFailed", { status: response.status })
      : payload || t("requestFailed", { status: response.status });
    const error = new Error(message);
    error.status = response.status;
    throw error;
  }
  return payload;
}

function element(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined && text !== null) node.textContent = String(text);
  return node;
}

function actionButton(label, callback, className = "secondary") {
  const button = element("button", className, label);
  button.type = "button";
  button.addEventListener("click", async () => {
    button.disabled = true;
    try {
      await callback();
    } catch (error) {
      showNotice(error.message, true);
    } finally {
      button.disabled = false;
    }
  });
  return button;
}

function resultRow(title, detail) {
  const row = element("div", "result-row");
  const main = element("div", "result-main");
  main.append(element("div", "result-title", title), element("div", "result-meta", detail));
  const actions = element("div", "result-actions");
  row.append(main, actions);
  return { row, main, actions };
}

function showSignedIn(signedIn) {
  byId("auth-panel").hidden = signedIn;
  byId("app-panel").hidden = !signedIn;
  byId("profile-control").hidden = !signedIn;
  byId("logout-button").hidden = !signedIn;
  if (!signedIn) byId("profile-control").open = false;
}

async function signIn(path, body) {
  const result = await api(path, { method: "POST", body: JSON.stringify(body) });
  sessionStorage.setItem(tokenKey, result.accessToken);
  currentUser = result.user;
  await loadApplication();
}

async function loadApplication() {
  showSignedIn(true);
  showNotice("");
  try {
    currentUser = await api("/api/users/me");
    byId("welcome-name").textContent = t("welcomeName", { name: currentUser.name });
    byId("profile-form").elements.name.value = currentUser.name;
    await Promise.all([loadMyShelf(), loadFriendLists()]);
  } catch (error) {
    if (error.status === 401) {
      sessionStorage.removeItem(tokenKey);
      showSignedIn(false);
    }
    showNotice(error.message, true);
  }
}

function createBookCover(book) {
  const frame = element("div", "book-cover-frame");
  const placeholder = () => element("span", "book-cover-placeholder", t("coverUnavailable"));
  if (!book.coverImageUrl) {
    frame.append(placeholder());
    return frame;
  }

  let coverUrl;
  try {
    coverUrl = new URL(book.coverImageUrl);
    if (coverUrl.protocol !== "https:") throw new Error("Cover URL must use HTTPS");
  } catch {
    frame.append(placeholder());
    return frame;
  }

  const image = element("img", "book-cover-image");
  image.src = coverUrl.href;
  image.alt = t("coverAlt", { title: book.title });
  image.loading = "lazy";
  image.decoding = "async";
  image.referrerPolicy = "no-referrer";
  image.addEventListener("error", () => frame.replaceChildren(placeholder()), { once: true });
  frame.append(image);
  return frame;
}

function renderBookDetails(row, main, book, shelfInfo) {
  row.classList.add("book-row");
  row.insertBefore(createBookCover(book), main);
  main.replaceChildren(element("div", "result-title", book.title));
  main.append(element("div", "result-meta", book.author));
  const shelfInfoElement = shelfInfo ? element("div", "result-meta", shelfInfo) : null;
  if (shelfInfoElement) main.append(shelfInfoElement);
  if (book.description) main.append(element("p", "book-description", book.description));
  return shelfInfoElement;
}

function reviewSummary(review) {
  const content = review.content ? ` · ${review.content}` : "";
  return t("reviewSummary", { rating: review.rating ?? t("notRated"), content });
}

async function renderShelf(target, entries, ownShelf) {
  target.replaceChildren();
  if (!entries.length) {
    target.append(element("p", "empty-state", t("emptyShelf")));
    return;
  }
  const books = await Promise.all(entries.map((entry) => api(`/api/books/${entry.bookId}`)));
  entries.forEach((entry, index) => {
    const book = books[index];
    const item = element("div", "shelf-book-item");
    const { row, main, actions } = resultRow("", "");
    const shelfInfo = renderBookDetails(
      row,
      main,
      book,
      `${t(`status_${entry.status}`)} · ${t(`visibility_${entry.visibility}`)}`
    );
    const reviewEditor = element("div", "review-editor");
    reviewEditor.hidden = true;
    let reviewButton;
    reviewButton = actionButton(t(ownShelf ? "addReview" : "viewReview"), () =>
      openReviewEditor(reviewEditor, entry, ownShelf, reviewButton));
    actions.append(reviewButton);
    if (ownShelf) {
      const status = document.createElement("select");
      ["WANT_TO_READ", "READING", "READ", "DID_NOT_FINISH"].forEach((value) => {
        const option = element("option", "", t(`status_${value}`));
        option.value = value;
        option.selected = value === entry.status;
        status.append(option);
      });
      const visibility = document.createElement("select");
      ["PRIVATE", "FRIENDS", "PUBLIC"].forEach((value) => {
        const option = element("option", "", t(`visibility_${value}`));
        option.value = value;
        option.selected = value === entry.visibility;
        visibility.append(option);
      });
      actions.append(status, visibility);
      let savedStatus = entry.status;
      let savedVisibility = entry.visibility;
      const updateShelfField = async (field) => {
        status.disabled = true;
        visibility.disabled = true;
        try {
          await api(`/api/users/me/shelf/${entry.id}`, {
            method: "PATCH",
            body: JSON.stringify({
              [field]: field === "status" ? status.value : visibility.value
            })
          });
          savedStatus = status.value;
          savedVisibility = visibility.value;
          shelfInfo.textContent = `${t(`status_${savedStatus}`)} · ${t(`visibility_${savedVisibility}`)}`;
          showNotice(t("shelfUpdated"));
          const filter = byId("shelf-status-filter").value;
          if (field === "status" && filter && filter !== savedStatus) {
            item.remove();
            const shelfList = byId("my-shelf");
            if (!shelfList.querySelector(".shelf-book-item")) {
              shelfList.append(element("p", "empty-state", t("emptyShelf")));
            }
          }
        } catch (error) {
          status.value = savedStatus;
          visibility.value = savedVisibility;
          showNotice(error.message, true);
        } finally {
          status.disabled = false;
          visibility.disabled = false;
        }
      };
      status.addEventListener("change", () => updateShelfField("status"));
      visibility.addEventListener("change", () => updateShelfField("visibility"));
      actions.append(actionButton(t("remove"), async () => {
        await api(`/api/users/me/shelf/${entry.id}`, { method: "DELETE" });
        showNotice(t("bookRemoved"));
        await loadMyShelf();
      }, "quiet-button"));
    }
    item.append(row, reviewEditor);
    target.append(item);
  });
}

async function loadMyShelf() {
  const status = byId("shelf-status-filter").value;
  const statusQuery = status ? `&status=${encodeURIComponent(status)}` : "";
  const page = await api(`/api/users/me/shelf?size=100&sort=updatedAt&direction=desc${statusQuery}`);
  await renderShelf(byId("my-shelf"), page.content, true);
}

async function loadFriendLists() {
  const [incoming, outgoing, friends] = await Promise.all([
    api("/api/users/me/friend-requests/incoming"),
    api("/api/users/me/friend-requests/outgoing"),
    api("/api/users/me/friends")
  ]);
  const incomingList = byId("incoming-requests");
  relationshipStatusByReader = new Map();
  incoming.forEach((request) => relationshipStatusByReader.set(request.requesterId, "INCOMING"));
  outgoing.forEach((request) => relationshipStatusByReader.set(request.addresseeId, "OUTGOING"));
  friends.forEach((friend) => relationshipStatusByReader.set(friend.id, "ACCEPTED"));
  incomingList.replaceChildren();
  if (!incoming.length) incomingList.append(element("p", "empty-state", t("noIncoming")));
  incoming.forEach((request) => {
    const { row, actions } = resultRow(
      request.requesterName || t("readerNumber", { id: request.requesterId }),
      t("wantsToConnect")
    );
    actions.append(actionButton(t("accept"), async () => {
      await api(`/api/users/me/friend-requests/${request.id}/accept`, { method: "POST" });
      await loadFriendLists();
      showNotice(t("friendRequestAccepted"));
    }));
    actions.append(actionButton(t("decline"), async () => {
      await api(`/api/users/me/friend-requests/${request.id}/decline`, { method: "POST" });
      await loadFriendLists();
      showNotice(t("friendRequestDeclined"));
    }, "quiet-button"));
    incomingList.append(row);
  });
  const outgoingList = byId("outgoing-requests");
  outgoingList.replaceChildren();
  if (!outgoing.length) outgoingList.append(element("p", "empty-state", t("noOutgoing")));
  outgoing.forEach((request) => {
    const { row, actions } = resultRow(
      request.addresseeName || t("readerNumber", { id: request.addresseeId }),
      t("requestPending")
    );
    actions.append(actionButton(t("cancel"), async () => {
      await api(`/api/users/me/friend-requests/${request.id}`, { method: "DELETE" });
      await loadFriendLists();
      showNotice(t("friendRequestCancelled"));
    }, "quiet-button"));
    outgoingList.append(row);
  });
  const friendsList = byId("friends-list");
  friendsList.replaceChildren();
  if (!friends.length) friendsList.append(element("p", "empty-state", t("noFriends")));
  friends.forEach((friend) => {
    const { row, actions } = resultRow(friend.name, t("readerNumber", { id: friend.id }));
    actions.append(actionButton(t("viewShelf"), async () => {
      const page = await api(`/api/users/${friend.id}/shelf?size=100`);
      byId("friend-shelf-title").textContent = t("friendShelfTitle", { name: friend.name });
      byId("friend-shelf-section").hidden = false;
      await renderShelf(byId("friend-shelf"), page.content, false);
      byId("friend-shelf-section").scrollIntoView({ behavior: "smooth", block: "start" });
    }));
    actions.append(actionButton(t("removeFriend"), async () => {
      await api(`/api/users/me/friend-requests/${friend.friendshipId}`, { method: "DELETE" });
      await loadFriendLists();
      showNotice(t("friendRemoved"));
    }, "quiet-button"));
    friendsList.append(row);
  });
}

function readerRequestAction(reader) {
  const relationshipStatus = relationshipStatusByReader.get(reader.id);
  const existingRelationshipLabels = {
    ACCEPTED: "alreadyFriends",
    INCOMING: "requestReceived",
    OUTGOING: "requestPending"
  };
  if (relationshipStatus) {
    const button = element("button", "secondary", t(existingRelationshipLabels[relationshipStatus]));
    button.type = "button";
    button.disabled = true;
    return button;
  }

  const button = element("button", "secondary", t("sendRequest"));
  button.type = "button";
  button.addEventListener("click", async () => {
    button.disabled = true;
    const currentRelationship = relationshipStatusByReader.get(reader.id);
    if (currentRelationship) {
      button.textContent = t(existingRelationshipLabels[currentRelationship]);
      return;
    }
    try {
      await api("/api/users/me/friend-requests", {
        method: "POST",
        body: JSON.stringify({ addresseeId: reader.id })
      });
      relationshipStatusByReader.set(reader.id, "OUTGOING");
      button.textContent = t("requestPending");
      showNotice(t("friendRequestSent"));
    } catch (error) {
      button.disabled = false;
      showNotice(error.message, true);
      return;
    }

    try {
      await loadFriendLists();
    } catch (error) {
      showNotice(error.message, true);
    }
  });
  return button;
}

async function openReviewEditor(container, entry, ownShelf, button) {
  if (!container.hidden) {
    container.hidden = true;
    button.textContent = t(ownShelf ? "addReview" : "viewReview");
    return;
  }

  container.replaceChildren();
  container.hidden = false;
  button.textContent = t("closeReview");
  let review;
  try {
    review = await api(`/api/shelf-entries/${entry.id}/review`);
  } catch (error) {
    if (error.status !== 404) {
      container.hidden = true;
      button.textContent = t(ownShelf ? "addReview" : "viewReview");
      throw error;
    }
  }

  if (!ownShelf) {
    container.append(element("p", "review-display", review ? reviewSummary(review) : t("noReviewYet")));
    return;
  }

  const form = document.createElement("form");
  form.className = "inline-form review-form";
  const ratingLabel = element("label", "", t("ratingLabel"));
  const rating = document.createElement("select");
  rating.name = "rating";
  const noRating = element("option", "", t("noRating"));
  noRating.value = "";
  rating.append(noRating);
  for (let value = 1; value <= 5; value++) {
    const option = element("option", "", value);
    option.value = value;
    rating.append(option);
  }
  rating.value = review?.rating ?? "";
  ratingLabel.append(rating);

  const reviewLabel = element("label", "grow", t("reviewLabel"));
  const content = document.createElement("textarea");
  content.name = "content";
  content.rows = 2;
  content.maxLength = 5000;
  content.value = review?.content ?? "";
  reviewLabel.append(content);

  const saveButton = element("button", "", t("saveReview"));
  saveButton.type = "submit";
  const deleteButton = actionButton(t("delete"), async () => {
    await api(`/api/users/me/shelf/${entry.id}/review`, { method: "DELETE" });
    review = null;
    rating.value = "";
    content.value = "";
    deleteButton.hidden = true;
    showNotice(t("reviewDeleted"));
  }, "quiet-button");
  deleteButton.hidden = !review;
  form.append(ratingLabel, reviewLabel, saveButton, deleteButton);
  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const request = {
      rating: rating.value ? Number(rating.value) : null,
      content: content.value.trim() || null
    };
    try {
      review = await api(`/api/users/me/shelf/${entry.id}/review`, {
        method: review ? "PUT" : "POST",
        body: JSON.stringify(request)
      });
      rating.value = review.rating ?? "";
      content.value = review.content ?? "";
      deleteButton.hidden = false;
      showNotice(t("reviewSaved"));
    } catch (error) {
      showNotice(error.message, true);
    }
  });
  container.append(form);
}

byId("login-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  try {
    await signIn("/api/auth/login", formValues(form));
    form.reset();
  } catch (error) {
    showNotice(error.message, true);
  }
});

byId("register-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  try {
    await signIn("/api/auth/register", formValues(form));
    form.reset();
  } catch (error) {
    showNotice(error.message, true);
  }
});

byId("logout-button").addEventListener("click", () => {
  sessionStorage.removeItem(tokenKey);
  currentUser = undefined;
  showSignedIn(false);
  showNotice(t("signOutNotice"));
});

byId("profile-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  try {
    currentUser = await api("/api/users/me", {
      method: "PATCH",
      body: JSON.stringify(formValues(event.currentTarget))
    });
    byId("welcome-name").textContent = t("welcomeName", { name: currentUser.name });
    showNotice(t("nameUpdated"));
  } catch (error) {
    showNotice(error.message, true);
  }
});

byId("password-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  try {
    await api("/api/users/me/password", { method: "PATCH", body: JSON.stringify(formValues(form)) });
    form.reset();
    showNotice(t("passwordUpdated"));
  } catch (error) {
    showNotice(error.message, true);
  }
});

byId("book-search-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  bookSearchQuery = formValues(event.currentTarget).query.trim();
  bookSearchPage = 0;
  await loadBookSearchPage();
});

async function loadBookSearchPage() {
  const results = byId("book-results");
  const previousButton = byId("book-previous-page");
  const nextButton = byId("book-next-page");
  results.replaceChildren();
  byId("book-pagination").hidden = true;
  previousButton.disabled = true;
  nextButton.disabled = true;
  try {
    const page = await api(`/api/books?page=${bookSearchPage}&size=10&query=${encodeURIComponent(bookSearchQuery)}`);
    if (!page.content.length) results.append(element("p", "empty-state", t("noMatchingBooks")));
    page.content.forEach((book) => {
      const { row, main, actions } = resultRow("", "");
      renderBookDetails(row, main, book);
      actions.append(actionButton(t("addToShelf"), async () => {
        await api("/api/users/me/shelf", {
          method: "POST",
          body: JSON.stringify({ bookId: book.id })
        });
        await loadMyShelf();
        showNotice(t("bookAddedToShelf"));
      }));
      results.append(row);
    });
    if (page.totalPages > 1) {
      byId("book-page-label").textContent = t("pageLabel", {
        page: page.number + 1,
        totalPages: page.totalPages
      });
      previousButton.disabled = page.first;
      nextButton.disabled = page.last;
      byId("book-pagination").hidden = false;
    }
  } catch (error) {
    showNotice(error.message, true);
  }
}

byId("book-previous-page").addEventListener("click", async () => {
  bookSearchPage--;
  await loadBookSearchPage();
});
byId("book-next-page").addEventListener("click", async () => {
  bookSearchPage++;
  await loadBookSearchPage();
});

byId("book-create-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const values = formValues(form);
  Object.keys(values).forEach((key) => { if (!values[key]) delete values[key]; });
  try {
    const book = await api("/api/books", { method: "POST", body: JSON.stringify(values) });
    await api("/api/users/me/shelf", { method: "POST", body: JSON.stringify({ bookId: book.id }) });
    form.reset();
    await loadMyShelf();
    showNotice(t("bookAddedToCatalog"));
  } catch (error) {
    showNotice(error.message, true);
  }
});

byId("refresh-shelf").addEventListener("click", async () => {
  try {
    await loadMyShelf();
    showNotice(t("shelfRefreshed"));
  } catch (error) {
    showNotice(error.message, true);
  }
});
byId("shelf-status-filter").addEventListener("change", async () => {
  try {
    await loadMyShelf();
  } catch (error) {
    showNotice(error.message, true);
  }
});

byId("reader-search-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const query = formValues(event.currentTarget).query.trim();
  const results = byId("reader-results");
  results.replaceChildren();
  try {
    const page = await api(`/api/users?query=${encodeURIComponent(query)}&size=100`);
    const readers = page.content.filter((reader) => reader.id !== currentUser.id);
    if (!readers.length) results.append(element("p", "empty-state", t("noReadersFound")));
    readers.forEach((reader) => {
      const { row, actions } = resultRow(reader.name, t("readerNumber", { id: reader.id }));
      actions.append(readerRequestAction(reader));
      results.append(row);
    });
  } catch (error) {
    showNotice(error.message, true);
  }
});

byId("close-friend-shelf").addEventListener("click", () => { byId("friend-shelf-section").hidden = true; });

if (sessionStorage.getItem(tokenKey)) loadApplication();
