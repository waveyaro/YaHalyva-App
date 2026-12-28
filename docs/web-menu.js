(() => {
  const S = () => window.YaHalyavaStore;
  const expandedMenuKeys = {};
  const FEEDBACK_COOLDOWN_MS = 15000;
  let lastFeedbackSubmitAt = 0;

  function fallbackHumanChallenge() {
    const left = 3 + Math.floor(Math.random() * 14);
    const right = 2 + Math.floor(Math.random() * 12);
    return { prompt: `${left} + ${right} = ?`, answer: left + right };
  }

  function openModal(title, renderFn) {
    const modal = document.getElementById("adminModal");
    const titleEl = document.getElementById("adminModalTitle");
    const bodyEl = document.getElementById("adminModalBody");
    if (!modal || !titleEl || !bodyEl) return;
    titleEl.textContent = title || "YaHalyava";
    bodyEl.innerHTML = "";
    renderFn(bodyEl, () => { modal.hidden = true; });
    modal.hidden = false;
  }

  function accentClass(accent) {
    const map = {
      CORAL: "ad-accent-coral",
      EMERALD: "ad-accent-emerald",
      BLUE: "ad-accent-blue",
      GOLD: "ad-accent-gold",
      DARK: "ad-accent-dark"
    };
    return map[accent] || "ad-accent-coral";
  }

  function renderAdBannerElement(ad) {
    const st = S();
    const wrap = document.createElement("div");
    wrap.className = `live-ad-card ${accentClass(ad.textAccentColor)}`;
    const link = st.safeUrl(ad.targetUrl);
    const height = Math.max(72, Math.min(260, Number(ad.heightDp) || 120));

    if (ad.adType === "HTML_CODE" && ad.htmlCode) {
      wrap.classList.add("is-html-ad");
      const label = document.createElement("div");
      label.className = "ad-micro-tag";
      label.textContent = "РЕКЛАМА";
      wrap.appendChild(label);
      const frame = document.createElement("iframe");
      frame.className = "ad-sandbox-frame";
      frame.setAttribute("sandbox", "");
      frame.setAttribute("referrerpolicy", "no-referrer");
      frame.setAttribute("title", ad.title || "Реклама");
      frame.style.height = `${height}px`;
      frame.srcdoc = String(ad.htmlCode);
      wrap.appendChild(frame);
      return wrap;
    }

    if (ad.adType === "IMAGE_BANNER") {
      const imgSrc = st.safeImageUrl(ad.imageUri, "");
      wrap.classList.add("is-image-ad");
      wrap.innerHTML = `
        <div class="ad-micro-tag">РЕКЛАМА</div>
        ${imgSrc ? `<img class="ad-banner-img" style="max-height:${height + 40}px;" src="${st.escapeHtml(imgSrc)}" alt="${st.escapeHtml(ad.title)}" referrerpolicy="no-referrer" />` : ""}
        <div class="ad-image-caption">
          <strong>${st.escapeHtml(ad.textHeadline || ad.title)}</strong>
          ${link ? `<a class="claim-btn focusable" href="${st.escapeHtml(link)}" target="_blank" rel="noopener noreferrer">${st.escapeHtml(ad.textCtaLabel || "Детальніше →")}</a>` : ""}
        </div>
      `;
      return wrap;
    }

    wrap.innerHTML = `
      <div class="live-ad-text">
        <span class="ad-micro-tag">РЕКЛАМА • YAHALYAVA</span>
        <strong>${st.escapeHtml(ad.textHeadline || ad.title)}</strong>
        ${ad.textBody ? `<p>${st.escapeHtml(ad.textBody)}</p>` : ""}
      </div>
      ${link ? `<a class="claim-btn focusable" href="${st.escapeHtml(link)}" target="_blank" rel="noopener noreferrer">${st.escapeHtml(ad.textCtaLabel || "Детальніше →")}</a>` : ""}
    `;
    return wrap;
  }

  const ADSENSE_CLIENT_ID = "ca-pub-9602366387367665";

  function renderGoogleAdElement(styleKind, lang, rawCfg, slotKind) {
    const st = S();
    const cfg = rawCfg || (st && st.getAdConfig ? st.getAdConfig() : null);
    if (!cfg || !cfg.googleAdsEnabled) return null;
    const slotId = slotKind === "detail"
      ? String(cfg.webDetailSlotId || "").trim()
      : String(cfg.webInFeedSlotId || "").trim();
    if (!slotId || !/^[0-9]+$/.test(slotId)) return null;

    const isNative = styleKind === "native";
    const card = document.createElement("aside");
    card.className = "google-ad-card " + (isNative ? "is-native" : "is-banner");
    card.setAttribute("aria-label", st.tr(lang, "Реклама Google", "Google Anzeige", "Google Ad", "Реклама Google"));

    const head = document.createElement("div");
    head.className = "google-ad-head";
    const badge = document.createElement("span");
    badge.className = "google-ad-label";
    badge.textContent = st.tr(lang, "Реклама", "Anzeige", "Ad", "Реклама");
    const brand = document.createElement("span");
    brand.className = "google-ad-brand";
    brand.textContent = "Google";
    head.appendChild(badge);
    head.appendChild(brand);

    const ins = document.createElement("ins");
    ins.className = "adsbygoogle";
    ins.style.display = "block";
    ins.setAttribute("data-ad-client", ADSENSE_CLIENT_ID);
    ins.setAttribute("data-ad-slot", slotId);
    ins.setAttribute("data-ad-format", isNative ? "fluid" : "auto");
    ins.setAttribute("data-full-width-responsive", "true");

    card.appendChild(head);
    card.appendChild(ins);

    if (typeof MutationObserver !== "undefined") {
      try {
        const obs = new MutationObserver(() => {
          const status = ins.getAttribute("data-ad-status");
          if (status === "unfilled") {
            card.classList.add("is-unfilled");
            obs.disconnect();
          } else if (status === "filled") {
            card.classList.remove("is-unfilled");
            card.classList.add("is-filled");
            obs.disconnect();
          }
        });
        obs.observe(ins, { attributes: true, attributeFilter: ["data-ad-status"] });
      } catch (_) {}
    }

    const pushAd = () => {
      try {
        if (!card.isConnected) return;
        window.adsbygoogle = window.adsbygoogle || [];
        window.adsbygoogle.push({});
      } catch (_) {
        card.classList.add("is-unfilled");
      }
    };
    if (typeof requestAnimationFrame === "function") {
      requestAnimationFrame(pushAd);
    } else {
      setTimeout(pushAd, 50);
    }

    setTimeout(() => {
      const status = ins.getAttribute("data-ad-status");
      const h = ins.offsetHeight || 0;
      if (status === "unfilled" || (!status && h < 12)) {
        card.classList.add("is-unfilled");
      }
    }, 4500);

    return card;
  }

  function openMenuInfoModal(item, lang) {
    const st = S();
    openModal(item.title || "Інформація", (body, close) => {
      const img = st.safeImageUrl(item.imageUri, "");
      const link = st.safeUrl(item.actionValue);
      body.innerHTML = `
        ${img ? `<div class="menu-info-hero"><img src="${st.escapeHtml(img)}" alt="${st.escapeHtml(item.title)}" referrerpolicy="no-referrer" /></div>` : ""}
        <div class="menu-info-head">
          <span class="menu-info-emoji">${st.escapeHtml(st.menuIconEmoji(item.iconKey))}</span>
          <div>
            <h3 style="margin:0;">${st.escapeHtml(item.title)}</h3>
            ${item.subtitle ? `<p style="margin:4px 0 0;color:var(--text-muted);font-size:0.9em;">${st.escapeHtml(item.subtitle)}</p>` : ""}
          </div>
        </div>
        ${item.bodyText ? `<pre class="modal-description">${st.escapeHtml(item.bodyText)}</pre>` : ""}
        <div class="modal-actions">
          ${link ? `<a class="primary-btn focusable" href="${st.escapeHtml(link)}" target="_blank" rel="noopener noreferrer">${st.escapeHtml(item.ctaLabel || st.tr(lang, "Перейти ↗", "Öffnen ↗", "Open ↗", "Перейти ↗"))}</a>` : ""}
          <button class="secondary-btn focusable" type="button" data-close-m="1">${st.tr(lang, "Закрити", "Schließen", "Close", "Закрыть")}</button>
        </div>
        <div class="ad-slot-stack" data-menu-info-ad="1"></div>
      `;
      body.querySelector("[data-close-m]").onclick = close;
      const infoAdSlot = body.querySelector("[data-menu-info-ad]");
      if (infoAdSlot) {
        const gAd = renderGoogleAdElement("banner", lang, null, "detail");
        if (gAd) infoAdSlot.appendChild(gAd);
      }
    });
  }

  function openFeedbackModal(ctx) {
    const st = S();
    const lang = ctx.lang;
    const rawUser = ctx.state.currentUser;
    const listedUser = rawUser && Array.isArray(ctx.state.usersList)
      ? ctx.state.usersList.find((item) => String(item.id) === String(rawUser.id))
      : null;
    const u = listedUser || rawUser;

    openModal(st.tr(lang, "Повідомити про помилку / Ідея", "Feedback & Ideen", "Report a Bug / Idea", "Сообщить об ошибке / Идея"), (body, close) => {
      if (!u) {
        body.innerHTML = `
          <div class="feedback-auth-gate">
            <strong>🔒 ${st.escapeHtml(st.tr(lang,
              "Потрібна реєстрація або вхід",
              "Registrierung oder Anmeldung erforderlich",
              "Sign in or register required",
              "Нужна регистрация или вход"
            ))}</strong>
            <p>${st.escapeHtml(st.tr(lang,
              "Щоб захистити форму від ботів і спаму, надсилати повідомлення можуть лише зареєстровані користувачі (за Email або номером телефону). Після входу форма відкриється автоматично.",
              "Um Spam und Bots zu verhindern, können nur registrierte Nutzer (per E-Mail oder Telefon) schreiben.",
              "To prevent bots and spam, only registered users (via Email or phone number) can send feedback.",
              "Чтобы защитить форму от ботов и спама, писать могут только зарегистрированные пользователи (по Email или номеру телефона). После входа форма откроется автоматически."
            ))}</p>
            <div class="feedback-auth-actions">
              <button class="primary-btn focusable" id="fbGoRegisterBtn" type="button">${st.escapeHtml(st.tr(lang,
                "Зареєструватися (Email / телефон)",
                "Registrieren (E-Mail / Telefon)",
                "Register (Email / Phone)",
                "Зарегистрироваться (Email / телефон)"
              ))}</button>
              <button class="secondary-btn focusable" id="fbGoLoginBtn" type="button">${st.escapeHtml(st.tr(lang,
                "Увійти",
                "Anmelden",
                "Sign in",
                "Войти"
              ))}</button>
            </div>
          </div>
          <div class="modal-actions">
            <button class="secondary-btn" type="button" data-close-m="1">${st.tr(lang, "Скасувати", "Abbrechen", "Cancel", "Отмена")}</button>
          </div>
        `;
        body.querySelector("[data-close-m]").onclick = close;
        body.querySelector("#fbGoRegisterBtn").onclick = () => {
          close();
          if (typeof ctx.openUserAuthForFeedback === "function") {
            ctx.openUserAuthForFeedback("register");
          } else {
            ctx.state.userAuthTab = "register";
            ctx.state.nav = "user";
            ctx.render({ refreshUser: true, refreshAdmin: false });
          }
        };
        body.querySelector("#fbGoLoginBtn").onclick = () => {
          close();
          if (typeof ctx.openUserAuthForFeedback === "function") {
            ctx.openUserAuthForFeedback("login");
          } else {
            ctx.state.userAuthTab = "login";
            ctx.state.nav = "user";
            ctx.render({ refreshUser: true, refreshAdmin: false });
          }
        };
        return;
      }

      if (u.isActive === false) {
        body.innerHTML = `
          <div class="feedback-auth-gate">
            <strong>⛔ ${st.escapeHtml(st.tr(lang,
              "Акаунт заблоковано",
              "Konto gesperrt",
              "Account blocked",
              "Аккаунт заблокирован"
            ))}</strong>
            <p>${st.escapeHtml(st.tr(lang,
              "Надсилання звернень тимчасово обмежено для цього акаунту.",
              "Das Senden von Feedback ist für dieses Konto derzeit gesperrt.",
              "Submitting feedback is currently disabled for this account.",
              "Отправка обращений временно ограничена для этого аккаунта."
            ))}</p>
          </div>
          <div class="modal-actions">
            <button class="secondary-btn" type="button" data-close-m="1">${st.tr(lang, "Закрити", "Schließen", "Close", "Закрыть")}</button>
          </div>
        `;
        body.querySelector("[data-close-m]").onclick = close;
        return;
      }

      const makeChallenge = () => (typeof ctx.generateHumanChallenge === "function" ? ctx.generateHumanChallenge() : fallbackHumanChallenge());
      let challenge = makeChallenge();
      const authorContact = [u.email, u.phone].filter(Boolean).join(" • ");
      const authChannel = (u.email && u.phone) ? "EMAIL_PHONE" : (u.phone ? "PHONE" : "EMAIL");
      const channelBadge = authChannel === "EMAIL_PHONE"
        ? "Email / Тел"
        : (authChannel === "PHONE" ? st.tr(lang, "Телефон", "Telefon", "Phone", "Телефон") : "Email");
      const recent = (st.local.feedbackItems || [])
        .filter((f) => f.authorUserId != null && String(f.authorUserId) === String(u.id))
        .slice(0, 5);

      body.innerHTML = `
        <p style="margin:0;color:var(--text-muted);font-size:0.86em;">
          ${st.escapeHtml(st.tr(lang,
            "Звернення збережеться в цьому браузері та з'явиться в Адмін-панелі у вкладці «Відгуки».",
            "Nachrichten werden in diesem Browser gespeichert und erscheinen im Admin-Tab «Feedback».",
            "Your message is saved in this browser and appears in the Admin panel's Feedback tab.",
            "Обращение сохранится в этом браузере и появится в Админ-панели во вкладке «Отзывы»."
          ))}
        </p>
        <div class="feedback-author-bar">
          <div>
            <strong>👤 ${st.escapeHtml(u.fullName || authorContact || "Користувач")}</strong>
            ${authorContact ? `<div><span>${st.escapeHtml(authorContact)}</span></div>` : ""}
          </div>
          <span class="device-pill">${st.escapeHtml(channelBadge)}</span>
        </div>
        <div class="form-grid">
          <div class="form-field">
            <label for="fbType">${st.tr(lang, "Тип", "Typ", "Type", "Тип")}</label>
            <select id="fbType">
              <option value="IDEA">💡 ${st.tr(lang, "Ідея / Пропозиція", "Idee", "Idea", "Идея / Предложение")}</option>
              <option value="BUG">🐞 ${st.tr(lang, "Помилка / Баг", "Fehler", "Bug", "Ошибка / Баг")}</option>
              <option value="PARTNER">🤝 ${st.tr(lang, "Співпраця", "Partner", "Partnership", "Сотрудничество")}</option>
            </select>
          </div>
          <div class="form-field">
            <label for="fbTitle">${st.tr(lang, "Заголовок (необов'язково)", "Betreff (optional)", "Title (optional)", "Заголовок (необязательно)")}</label>
            <input id="fbTitle" type="text" maxlength="120" placeholder="${st.escapeHtml(st.tr(lang, "Коротко про суть...", "Kurz zusammengefasst...", "Short summary...", "Коротко о сути..."))}" />
          </div>
        </div>
        <div class="form-field">
          <label for="fbMsg">${st.tr(lang, "Повідомлення (від 10 символів)", "Nachricht (mind. 10 Zeichen)", "Message (min 10 chars)", "Сообщение (от 10 символов)")}</label>
          <textarea id="fbMsg" rows="4" maxlength="1500" placeholder="${st.escapeHtml(st.tr(lang, "Опишіть ідею або проблему...", "Beschreiben Sie...", "Describe your idea or issue...", "Опишите идею или проблему..."))}"></textarea>
        </div>
        <div class="hp-trap" aria-hidden="true">
          <label for="fbWebsiteHp">Website</label>
          <input id="fbWebsiteHp" type="text" tabindex="-1" autocomplete="off" />
        </div>
        <div class="human-check-box">
          <div class="human-check-head">
            <strong>🛡️ ${st.escapeHtml(st.tr(lang, "Перевірка: ви людина?", "Sicherheitsfrage", "Human check", "Проверка: вы человек?"))}</strong>
          </div>
          <p class="human-check-hint">${st.escapeHtml(st.tr(lang, "Розв'яжіть простий приклад для захисту від ботів:", "Lösen Sie die Aufgabe gegen Bots:", "Solve the quick math check to block bots:", "Решите простой пример для защиты от ботов:"))}</p>
          <div class="human-check-row">
            <span class="human-check-q" id="fbCaptchaQ">${st.escapeHtml(challenge.prompt)}</span>
            <input class="human-check-input" id="fbCaptchaInput" type="text" inputmode="numeric" autocomplete="off" placeholder="${st.escapeHtml(st.tr(lang, "Відповідь", "Antwort", "Answer", "Ответ"))}" />
            <button class="human-check-refresh focusable" id="fbCaptchaRefresh" type="button" aria-label="${st.escapeHtml(st.tr(lang, "Оновити приклад", "Neue Aufgabe", "Refresh question", "Обновить пример"))}">↻</button>
          </div>
        </div>
        <div class="modal-actions">
          <button class="primary-btn" id="fbSendBtn" type="button">${st.tr(lang, "Надіслати", "Senden", "Send", "Отправить")}</button>
          <button class="secondary-btn" type="button" data-close-m="1">${st.tr(lang, "Скасувати", "Abbrechen", "Cancel", "Отмена")}</button>
        </div>
        ${recent.length ? `
          <div class="menu-sub-divider"></div>
          <strong style="font-size:0.9em;">${st.tr(lang, "Ваші останні звернення", "Ihre letzten Meldungen", "Your recent submissions", "Ваши последние обращения")} (${recent.length})</strong>
          <div class="stack-sm">
            ${recent.map((f) => `
              <div class="tool-result-item">
                <div class="tool-result-top">
                  <strong>${st.escapeHtml(f.type === "BUG" ? "🐞" : (f.type === "PARTNER" ? "🤝" : "💡"))} ${st.escapeHtml(f.title || f.author || "Користувач")}</strong>
                  <span class="status-pill st-${st.escapeHtml((f.status || "NEW").toLowerCase())}">${st.escapeHtml(f.status || "NEW")}</span>
                </div>
                <span style="font-size:0.86em;">${st.escapeHtml(f.message)}</span>
                ${f.adminReply ? `<div class="reply-box"><strong>Адмін:</strong> ${st.escapeHtml(f.adminReply)}</div>` : ""}
              </div>
            `).join("")}
          </div>
        ` : ""}
      `;
      body.querySelector("[data-close-m]").onclick = close;
      const refreshChallenge = () => {
        challenge = makeChallenge();
        const qEl = body.querySelector("#fbCaptchaQ");
        const inEl = body.querySelector("#fbCaptchaInput");
        if (qEl) qEl.textContent = challenge.prompt;
        if (inEl) inEl.value = "";
      };
      body.querySelector("#fbCaptchaRefresh").onclick = refreshChallenge;

      body.querySelector("#fbSendBtn").onclick = () => {
        const hpVal = body.querySelector("#fbWebsiteHp").value.trim();
        if (hpVal) {
          close();
          return;
        }
        const now = Date.now();
        const waitMs = FEEDBACK_COOLDOWN_MS - (now - lastFeedbackSubmitAt);
        if (waitMs > 0) {
          const secs = Math.ceil(waitMs / 1000);
          ctx.showToast(st.tr(lang,
            `Зачекайте ${secs} сек. перед наступним зверненням`,
            `Bitte warten Sie ${secs} Sek.`,
            `Please wait ${secs}s before sending again`,
            `Подождите ${secs} сек. перед следующим обращением`
          ));
          return;
        }
        const freshListed = Array.isArray(ctx.state.usersList)
          ? ctx.state.usersList.find((item) => String(item.id) === String(u.id))
          : null;
        if ((freshListed && freshListed.isActive === false) || u.isActive === false) {
          ctx.showToast(st.tr(lang, "Акаунт заблоковано", "Konto gesperrt", "Account blocked", "Аккаунт заблокирован"));
          close();
          return;
        }
        const title = body.querySelector("#fbTitle").value.trim();
        const msg = body.querySelector("#fbMsg").value.trim();
        if (title.length > 120) {
          ctx.showToast(st.tr(lang, "Заголовок занадто довгий (до 120 символів)", "Betreff zu lang (max. 120)", "Title too long (max 120)", "Заголовок слишком длинный (до 120 символов)"));
          return;
        }
        if (msg.length < 10) {
          ctx.showToast(st.tr(lang, "Напишіть щонайменше 10 символів", "Mindestens 10 Zeichen eingeben", "Please write at least 10 characters", "Напишите минимум 10 символов"));
          return;
        }
        if (msg.length > 1500) {
          ctx.showToast(st.tr(lang, "Повідомлення занадто довге (до 1500 символів)", "Nachricht zu lang (max. 1500)", "Message too long (max 1500)", "Сообщение слишком длинное (до 1500 символов)"));
          return;
        }
        const rawAns = body.querySelector("#fbCaptchaInput").value.trim();
        if (!/^-?\d+$/.test(rawAns) || Number(rawAns) !== challenge.answer) {
          refreshChallenge();
          body.querySelector("#fbCaptchaInput").focus();
          ctx.showToast(st.tr(lang, "Невірна відповідь перевірки — спробуйте ще раз", "Falsche Antwort — bitte erneut versuchen", "Incorrect verification answer — try again", "Неверный ответ проверки — попробуйте ещё раз"));
          return;
        }
        const rawType = body.querySelector("#fbType").value;
        const safeType = (rawType === "BUG" || rawType === "PARTNER" || rawType === "IDEA") ? rawType : "IDEA";
        st.upsertInLocal("feedbackItems", "id", {
          id: st.makeId("fb"),
          authorUserId: u.id,
          author: u.fullName || u.email || u.phone || "Користувач",
          authorContact,
          authChannel,
          type: safeType,
          title,
          message: msg,
          status: "NEW",
          adminReply: "",
          createdAt: now
        });
        lastFeedbackSubmitAt = now;
        ctx.showToast(st.tr(lang, "Дякуємо! Звернення збережено.", "Danke! Gesendet.", "Thank you! Submitted.", "Спасибо! Обращение сохранено."));
        close();
        ctx.render({ refreshUser: false, refreshAdmin: true });
      };
    });
  }

  const ADVERTISER_SESSION_KEY = "yahalyava_current_advertiser";
  const ADVERTISER_CONTACT_EMAIL = "waveyaro@gmail.com";

  function getCurrentAdvertiser() {
    const st = S();
    try {
      const raw = localStorage.getItem(ADVERTISER_SESSION_KEY);
      if (!raw) return null;
      const parsed = JSON.parse(raw);
      if (!parsed || !parsed.id) return null;
      const list = (st && st.local && Array.isArray(st.local.advertisers)) ? st.local.advertisers : [];
      const fresh = list.find((a) => String(a.id) === String(parsed.id));
      if (!fresh) return null;
      return {
        id: fresh.id,
        companyName: fresh.companyName || "",
        email: fresh.email || "",
        phone: fresh.phone || "",
        messengerHandle: fresh.messengerHandle || "",
        isActive: fresh.isActive !== false,
        createdAt: fresh.createdAt || 0
      };
    } catch (_) {
      return null;
    }
  }

  function setCurrentAdvertiser(adv) {
    try {
      if (!adv) {
        localStorage.removeItem(ADVERTISER_SESSION_KEY);
        return;
      }
      localStorage.setItem(ADVERTISER_SESSION_KEY, JSON.stringify({
        id: adv.id,
        companyName: adv.companyName || "",
        email: adv.email || "",
        phone: adv.phone || "",
        messengerHandle: adv.messengerHandle || ""
      }));
    } catch (_) {}
  }

  function makeAdvSalt() {
    try {
      if (window.crypto && typeof crypto.getRandomValues === "function") {
        const bytes = new Uint8Array(12);
        crypto.getRandomValues(bytes);
        return Array.from(bytes).map((b) => b.toString(16).padStart(2, "0")).join("");
      }
    } catch (_) {}
    return Date.now().toString(36) + Math.random().toString(36).slice(2, 12);
  }

  async function hashAdvPassword(password, salt) {
    const input = `yahalyava_adv:${salt}:${String(password || "")}`;
    if (window.YaHalyavaCloudUsers && typeof window.YaHalyavaCloudUsers.sha256Hex === "function") {
      return window.YaHalyavaCloudUsers.sha256Hex(input);
    }
    if (window.crypto && crypto.subtle && typeof TextEncoder === "function") {
      const buf = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(input));
      return Array.from(new Uint8Array(buf)).map((b) => b.toString(16).padStart(2, "0")).join("");
    }
    let h = 2166136261;
    for (let i = 0; i < input.length; i++) {
      h ^= input.charCodeAt(i);
      h = Math.imul(h, 16777619);
    }
    return "fnv_" + (h >>> 0).toString(16);
  }

  function buildAdOrderSummaryText(order, lang) {
    const st = S();
    const loc = lang || "uk";
    const priceStr = st.formatCurrencyAmount(order.currency, order.quotedPrice);
    const lines = [
      st.tr(loc,
        "Заявка на розміщення реклами на YaHalyava (yahalyva.pp.ua)",
        "Werbeanfrage für YaHalyava (yahalyva.pp.ua)",
        "Advertising order for YaHalyava (yahalyva.pp.ua)",
        "Заявка на размещение рекламы на YaHalyava (yahalyva.pp.ua)"
      ),
      `${st.tr(loc, "Компанія", "Firma", "Company", "Компания")}: ${order.companyName || "—"}`,
      `${st.tr(loc, "Контакт", "Kontakt", "Contact", "Контакт")}: ${order.advertiserEmail || "—"}`,
      `${st.tr(loc, "Тариф", "Tarif", "Plan", "Тариф")}: ${order.planTitle || "—"} (${priceStr})`,
      `${st.tr(loc, "Назва кампанії", "Kampagne", "Campaign", "Кампания")}: ${order.adTitle || "—"}`,
      `${st.tr(loc, "Заголовок", "Überschrift", "Headline", "Заголовок")}: ${order.adTextHeadline || order.adTitle || "—"}`,
      `${st.tr(loc, "Текст", "Text", "Text", "Текст")}: ${order.adTextBody || "—"}`,
      `${st.tr(loc, "Посилання", "Link", "URL", "Ссылка")}: ${order.targetUrl || "—"}`
    ];
    return lines.join("\n");
  }

  function buildAdOrderMailto(order, lang) {
    const st = S();
    const loc = lang || "uk";
    const subject = st.tr(loc,
      `YaHalyava — Заявка на рекламу: ${order.companyName || ""}`,
      `YaHalyava — Werbeanfrage: ${order.companyName || ""}`,
      `YaHalyava — Ad Order: ${order.companyName || ""}`,
      `YaHalyava — Заявка на рекламу: ${order.companyName || ""}`
    );
    return `mailto:${ADVERTISER_CONTACT_EMAIL}?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(buildAdOrderSummaryText(order, loc))}`;
  }

  function buildAdOrderTelegramUrl(order, lang) {
    return `https://t.me/yahalyavaua?text=${encodeURIComponent(buildAdOrderSummaryText(order, lang))}`;
  }

  function openAdvertiserCabinetModal(ctx, initialTab) {
    const st = S();
    const lang = ctx.lang;
    let authTab = initialTab === "register" ? "register" : "login";
    let errorMsg = "";

    openModal(st.tr(lang, "🏢 Кабінет рекламодавця", "🏢 Werbekonto", "🏢 Advertiser Cabinet", "🏢 Кабинет рекламодателя"), (body, close) => {
      function draw() {
        const adv = getCurrentAdvertiser();
        if (adv) {
          const allOrders = (st.local && Array.isArray(st.local.adOrders)) ? st.local.adOrders : [];
          const myOrders = allOrders.filter((o) =>
            (o.advertiserId && String(o.advertiserId) === String(adv.id)) ||
            (adv.email && o.advertiserEmail && String(o.advertiserEmail).toLowerCase() === adv.email.toLowerCase())
          );
          body.innerHTML = `
            <div class="adv-cabinet-header">
              <div>
                <strong style="display:block;font-size:1.02em;">${st.escapeHtml(adv.companyName)}</strong>
                <span style="font-size:0.84em;color:var(--text-muted);">${st.escapeHtml(adv.email || adv.phone || "")}${adv.messengerHandle ? " • " + st.escapeHtml(adv.messengerHandle) : ""}</span>
              </div>
              <span class="adv-order-badge ${adv.isActive ? "is-approved" : "is-rejected"}">${adv.isActive ? st.tr(lang, "Активний", "Aktiv", "Active", "Активен") : st.tr(lang, "Заблоковано", "Gesperrt", "Blocked", "Заблокирован")}</span>
            </div>
            <div class="adv-top-bar">
              <strong style="font-size:0.94em;">${st.tr(lang, "Мої рекламні заявки", "Meine Buchungen", "My Ad Orders", "Мои рекламные заявки")} (${myOrders.length})</strong>
              <button class="primary-btn" id="advNewOrderBtn" type="button">+ ${st.tr(lang, "Прайс і нова заявка", "Preise & Buchen", "Rates & New Order", "Прайс и новая заявка")}</button>
            </div>
            <div class="stack-sm">
              ${myOrders.map((o) => {
                const status = String(o.status || "PENDING").toUpperCase();
                const stInfo = st.AD_ORDER_STATUSES[status] || { uk: status, de: status, en: status, ru: status };
                const stClass = status === "APPROVED" ? "is-approved" : (status === "REJECTED" ? "is-rejected" : "");
                const dateStr = o.createdAt ? new Date(o.createdAt).toLocaleDateString() : "";
                return `
                  <div class="tool-result-item">
                    <div class="tool-result-top">
                      <strong>${st.escapeHtml(o.adTitle || o.adTextHeadline || "—")}</strong>
                      <span class="adv-order-badge ${stClass}">${st.escapeHtml(stInfo[lang] || stInfo.uk)}</span>
                    </div>
                    <span style="font-size:0.83em;color:var(--text-muted);">${st.escapeHtml(o.planTitle || "")} • <strong>${st.escapeHtml(st.formatCurrencyAmount(o.currency, o.quotedPrice))}</strong>${dateStr ? " • " + st.escapeHtml(dateStr) : ""}</span>
                    ${o.targetUrl ? `<span style="font-size:0.79em;color:var(--emerald);word-break:break-all;">${st.escapeHtml(o.targetUrl)}</span>` : ""}
                    <div>
                      <a class="secondary-btn" style="display:inline-flex;font-size:0.8em;padding:5px 10px;text-decoration:none;" href="${st.escapeHtml(buildAdOrderMailto(o, lang))}">✉️ ${st.tr(lang, "Надіслати копію на Email", "Per E-Mail senden", "Send copy via Email", "Отправить копию на Email")}</a>
                    </div>
                  </div>
                `;
              }).join("") || `<p style="margin:4px 0;color:var(--text-muted);font-size:0.88em;">${st.tr(lang, "У вас ще немає рекламних заявок. Натисніть «Прайс і нова заявка», щоб обрати тариф у ₴ / € / $ / ₿.", "Noch keine Anfragen.", "No ad orders yet.", "У вас пока нет рекламных заявок. Нажмите «Прайс и новая заявка», чтобы выбрать тариф.")}</p>`}
            </div>
            <div class="adv-note-box">
              ${st.tr(lang,
                "💡 Заявки та профіль зберігаються у цьому браузері для модерації в Адмінці. Щоб миттєво передати замовлення менеджеру, натисніть «Надіслати копію на Email» (waveyaro@gmail.com).",
                "💡 Anfragen werden lokal gespeichert. Nutzen Sie „Per E-Mail senden“, um sie direkt an waveyaro@gmail.com zu schicken.",
                "💡 Orders are stored locally in this browser. Use “Send copy via Email” to send directly to waveyaro@gmail.com.",
                "💡 Заявки и профиль сохраняются в этом браузере. Чтобы сразу передать заказ администратору, нажмите «Отправить копию на Email» (waveyaro@gmail.com)."
              )}
            </div>
            <div class="modal-actions">
              <button class="secondary-btn" id="advLogoutBtn" type="button">${st.tr(lang, "Вийти з кабінету", "Abmelden", "Log out", "Выйти из кабинета")}</button>
              <button class="secondary-btn" type="button" data-close-m="1">${st.tr(lang, "Закрити", "Schließen", "Close", "Закрыть")}</button>
            </div>
          `;
          body.querySelector("#advNewOrderBtn").onclick = () => {
            close();
            openAdPricingModal(ctx);
          };
          body.querySelector("#advLogoutBtn").onclick = () => {
            setCurrentAdvertiser(null);
            ctx.showToast(st.tr(lang, "Ви вийшли з кабінету рекламодавця", "Abgemeldet", "Logged out", "Вы вышли из кабинета рекламодателя"));
            ctx.render({ refreshUser: false, refreshAdmin: false });
            draw();
          };
          body.querySelector("[data-close-m]").onclick = close;
          return;
        }

        body.innerHTML = `
          <div class="adv-top-bar">
            <div class="tool-chip-row" style="margin:0;">
              <button class="cat-chip ${authTab === "login" ? "is-active" : ""}" id="advTabLogin" type="button">${st.tr(lang, "Вхід", "Anmelden", "Login", "Вход")}</button>
              <button class="cat-chip ${authTab === "register" ? "is-active" : ""}" id="advTabReg" type="button">${st.tr(lang, "Реєстрація", "Registrieren", "Register", "Регистрация")}</button>
            </div>
            <button class="secondary-btn" id="advViewRatesBtn" type="button">💰 ${st.tr(lang, "Прайс (₴/€/$/₿)", "Preise", "Rates", "Расценки")}</button>
          </div>
          ${authTab === "login" ? `
            <div class="form-grid">
              <div class="form-field">
                <label for="advLoginId">${st.tr(lang, "Email або телефон *", "E-Mail oder Telefon *", "Email or phone *", "Email или телефон *")}</label>
                <input id="advLoginId" type="text" autocomplete="username" placeholder="company@example.com" />
              </div>
              <div class="form-field">
                <label for="advLoginPass">${st.tr(lang, "Пароль *", "Passwort *", "Password *", "Пароль *")}</label>
                <input id="advLoginPass" type="password" autocomplete="current-password" />
              </div>
            </div>
            ${errorMsg ? `<div class="adv-error-box">${st.escapeHtml(errorMsg)}</div>` : ""}
            <div class="modal-actions">
              <button class="primary-btn" id="advLoginSubmit" type="button">${st.tr(lang, "Увійти", "Anmelden", "Sign in", "Войти")}</button>
              <button class="secondary-btn" type="button" data-close-m="1">${st.tr(lang, "Закрити", "Schließen", "Close", "Закрыть")}</button>
            </div>
          ` : `
            <div class="form-grid">
              <div class="form-field">
                <label for="advRegCompany">${st.tr(lang, "Компанія / Бренд *", "Firma / Marke *", "Company / Brand *", "Компания / Бренд *")}</label>
                <input id="advRegCompany" type="text" placeholder="Моя кав'ярня" />
              </div>
              <div class="form-field">
                <label for="advRegEmail">Email *</label>
                <input id="advRegEmail" type="email" autocomplete="email" placeholder="brand@example.com" />
              </div>
              <div class="form-field">
                <label for="advRegPhone">${st.tr(lang, "Телефон", "Telefon", "Phone", "Телефон")}</label>
                <input id="advRegPhone" type="tel" placeholder="+380..." />
              </div>
              <div class="form-field">
                <label for="advRegMsg">Telegram / Месенджер</label>
                <input id="advRegMsg" type="text" placeholder="@username" />
              </div>
              <div class="form-field">
                <label for="advRegPass">${st.tr(lang, "Пароль (мін. 6 символів) *", "Passwort (min. 6 Zeichen) *", "Password (min 6 chars) *", "Пароль (мин. 6 символов) *")}</label>
                <input id="advRegPass" type="password" autocomplete="new-password" />
              </div>
              <div class="form-field">
                <label for="advRegPass2">${st.tr(lang, "Підтвердіть пароль *", "Passwort bestätigen *", "Confirm password *", "Подтвердите пароль *")}</label>
                <input id="advRegPass2" type="password" autocomplete="new-password" />
              </div>
            </div>
            ${errorMsg ? `<div class="adv-error-box">${st.escapeHtml(errorMsg)}</div>` : ""}
            <div class="modal-actions">
              <button class="primary-btn" id="advRegSubmit" type="button">${st.tr(lang, "Створити кабінет", "Konto erstellen", "Create Account", "Создать кабинет")}</button>
              <button class="secondary-btn" type="button" data-close-m="1">${st.tr(lang, "Закрити", "Schließen", "Close", "Закрыть")}</button>
            </div>
          `}
          <div class="adv-note-box">
            ${st.tr(lang,
              "Прямі контакти з питань реклами: waveyaro@gmail.com. Пароль зберігається у зашифрованому вигляді (SHA-256 із сіллю).",
              "Direkter Werbekontakt: waveyaro@gmail.com.",
              "Direct advertising contact: waveyaro@gmail.com.",
              "Прямые контакты по рекламе: waveyaro@gmail.com. Пароль хранится в виде хеша SHA-256 с солью."
            )}
          </div>
        `;

        body.querySelector("#advTabLogin").onclick = () => { authTab = "login"; errorMsg = ""; draw(); };
        body.querySelector("#advTabReg").onclick = () => { authTab = "register"; errorMsg = ""; draw(); };
        body.querySelector("#advViewRatesBtn").onclick = () => { close(); openAdPricingModal(ctx); };
        body.querySelector("[data-close-m]").onclick = close;

        if (authTab === "login") {
          body.querySelector("#advLoginSubmit").onclick = async () => {
            const loginId = body.querySelector("#advLoginId").value.trim().toLowerCase();
            const pass = body.querySelector("#advLoginPass").value;
            if (!loginId || !pass) {
              errorMsg = st.tr(lang, "Введіть Email/телефон і пароль.", "Bitte Zugangsdaten eingeben.", "Enter email/phone and password.", "Введите Email/телефон и пароль.");
              draw();
              return;
            }
            const list = (st.local && Array.isArray(st.local.advertisers)) ? st.local.advertisers : [];
            const found = list.find((a) =>
              (a.email && String(a.email).trim().toLowerCase() === loginId) ||
              (a.phone && String(a.phone).replace(/[^\d+]/g, "") === loginId.replace(/[^\d+]/g, "") && loginId.replace(/\D/g, "").length >= 6)
            );
            if (!found || !found.passwordHash || !found.passwordSalt) {
              errorMsg = st.tr(lang, "Акаунт рекламодавця не знайдено або ще не активований.", "Konto nicht gefunden.", "Advertiser account not found.", "Аккаунт рекламодателя не найден.");
              draw();
              return;
            }
            const candidate = await hashAdvPassword(pass, found.passwordSalt);
            if (candidate !== found.passwordHash) {
              errorMsg = st.tr(lang, "Невірний пароль.", "Falsches Passwort.", "Incorrect password.", "Неверный пароль.");
              draw();
              return;
            }
            if (found.isActive === false) {
              errorMsg = st.tr(lang, "Цей акаунт рекламодавця тимчасово заблоковано адміністратором.", "Konto gesperrt.", "This account is currently disabled.", "Этот аккаунт временно заблокирован.");
              draw();
              return;
            }
            setCurrentAdvertiser(found);
            errorMsg = "";
            ctx.showToast(st.tr(lang, "Вітаємо у кабінеті рекламодавця!", "Willkommen!", "Welcome!", "Добро пожаловать в кабинет рекламодателя!"));
            ctx.render({ refreshUser: false, refreshAdmin: false });
            draw();
          };
        } else {
          body.querySelector("#advRegSubmit").onclick = async () => {
            const companyName = body.querySelector("#advRegCompany").value.trim();
            const email = body.querySelector("#advRegEmail").value.trim().toLowerCase();
            const phone = body.querySelector("#advRegPhone").value.trim();
            const messengerHandle = body.querySelector("#advRegMsg").value.trim();
            const pass = body.querySelector("#advRegPass").value;
            const pass2 = body.querySelector("#advRegPass2").value;
            if (!companyName || !email || !email.includes("@")) {
              errorMsg = st.tr(lang, "Вкажіть назву компанії та коректний Email.", "Firma und gültige E-Mail angeben.", "Enter company name and valid email.", "Укажите название компании и корректный Email.");
              draw();
              return;
            }
            if (pass.length < 6) {
              errorMsg = st.tr(lang, "Пароль має містити щонайменше 6 символів.", "Passwort min. 6 Zeichen.", "Password must be at least 6 characters.", "Пароль должен содержать минимум 6 символов.");
              draw();
              return;
            }
            if (pass !== pass2) {
              errorMsg = st.tr(lang, "Паролі не збігаються.", "Passwörter stimmen nicht überein.", "Passwords do not match.", "Пароли не совпадают.");
              draw();
              return;
            }
            const list = (st.local && Array.isArray(st.local.advertisers)) ? st.local.advertisers : [];
            if (list.some((a) => a.email && String(a.email).trim().toLowerCase() === email)) {
              errorMsg = st.tr(lang, "Рекламодавець із таким Email уже зареєстрований. Перейдіть у «Вхід».", "E-Mail existiert bereits.", "Email already registered. Please sign in.", "Рекламодатель с таким Email уже зарегистрирован.");
              draw();
              return;
            }
            const salt = makeAdvSalt();
            const passwordHash = await hashAdvPassword(pass, salt);
            const record = {
              id: st.makeId("adv"),
              companyName,
              email,
              phone,
              messengerHandle,
              notes: "Зареєстровано на сайті",
              passwordSalt: salt,
              passwordHash,
              isActive: true,
              createdAt: Date.now()
            };
            st.upsertInLocal("advertisers", "id", record);
            setCurrentAdvertiser(record);
            errorMsg = "";
            ctx.showToast(st.tr(lang, "Кабінет рекламодавця створено!", "Konto erstellt!", "Advertiser account created!", "Кабинет рекламодателя создан!"));
            ctx.render({ refreshUser: false, refreshAdmin: true });
            draw();
          };
        }
      }
      draw();
    });
  }

  function openAdPricingModal(ctx) {
    const st = S();
    const lang = ctx.lang;
    let selectedCurrency = "UAH";
    let selectedPlanId = "";
    let submittedOrder = null;
    let draftBannerDataUrl = "";
    const draft = {
      company: "",
      contact: "",
      campaignTitle: "",
      headline: "",
      body: "",
      url: ""
    };

    const getPlanPrice = (p, cur) => (
      cur === "EUR" ? p.priceEur : (cur === "USD" ? p.priceUsd : (cur === "BTC" ? p.priceBtc : p.priceUah))
    );
    const locPlan = (p) => (
      st.getLocalizedPlan ? st.getLocalizedPlan(p, lang) : { title: p.title || "", description: p.description || "" }
    );

    openModal(st.tr(lang, "Реклама та розцінки", "Werbung & Preise", "Ad Pricing & Order", "Расценки и заказ рекламы"), (body, close) => {
      function syncDraftFromDom() {
        const compEl = body.querySelector("#ordCompany");
        const contEl = body.querySelector("#ordEmail");
        const campEl = body.querySelector("#ordCampaign");
        const headEl = body.querySelector("#ordTitle");
        const bodyEl = body.querySelector("#ordBody");
        const urlEl = body.querySelector("#ordUrl");
        if (compEl) draft.company = compEl.value;
        if (contEl) draft.contact = contEl.value;
        if (campEl) draft.campaignTitle = campEl.value;
        if (headEl) draft.headline = headEl.value;
        if (bodyEl) draft.body = bodyEl.value;
        if (urlEl) draft.url = urlEl.value;
      }

      function draw() {
        const plans = st.getPricingPlans().filter((p) => p.isActive !== false);
        const adv = getCurrentAdvertiser();
        const u = ctx.state.currentUser;
        if (!selectedPlanId && plans.length) {
          selectedPlanId = plans[0].id;
        }
        const selectedPlan = plans.find((p) => p.id === selectedPlanId) || plans[0] || null;
        if (selectedPlan) selectedPlanId = selectedPlan.id;

        if (submittedOrder) {
          body.innerHTML = `
            <div class="adv-cabinet-header">
              <div>
                <strong style="display:block;font-size:1.02em;">✅ ${st.tr(lang, "Заявку збережено!", "Anfrage gespeichert!", "Order saved!", "Заявка сохранена!")}</strong>
                <span style="font-size:0.86em;color:var(--text-muted);">${st.escapeHtml(submittedOrder.companyName)} • ${st.escapeHtml(submittedOrder.planTitle)} (${st.escapeHtml(st.formatCurrencyAmount(submittedOrder.currency, submittedOrder.quotedPrice))})</span>
              </div>
            </div>
            <p style="margin:0 0 12px;font-size:0.9em;line-height:1.5;color:var(--text);">
              ${st.tr(lang,
                "Заявка передана в чергу модерації у цьому браузері. Щоб власник сайту миттєво отримав її та погодив запуск/оплату, надішліть підтвердження в Email або Telegram:",
                "Die Anfrage wurde lokal gespeichert. Um den Eigentümer direkt zu benachrichtigen, senden Sie sie per E-Mail oder Telegram:",
                "Your order is saved in the review queue. To notify the site owner immediately and confirm launch/payment, send it via Email or Telegram:",
                "Заявка сохранена в очереди модерации. Чтобы владелец сайта сразу получил её и согласовал запуск/оплату, отправьте подтверждение на Email или в Telegram:"
              )}
            </p>
            <div class="modal-actions" style="flex-wrap:wrap;">
              <a class="primary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="${st.escapeHtml(buildAdOrderMailto(submittedOrder, lang))}">✉️ ${st.tr(lang, "Надіслати на Email", "Per E-Mail senden", "Send via Email", "Отправить на Email")}</a>
              <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="${st.escapeHtml(buildAdOrderTelegramUrl(submittedOrder, lang))}" target="_blank" rel="noopener noreferrer">✈️ ${st.tr(lang, "Надіслати в Telegram", "Per Telegram senden", "Send on Telegram", "Отправить в Telegram")}</a>
              <button class="secondary-btn" id="ordOpenAdvCabBtn" type="button">🏢 ${st.tr(lang, "Кабінет рекламодавця", "Werbekonto", "Advertiser Cabinet", "Кабинет рекламодателя")}</button>
              <button class="secondary-btn" type="button" data-close-m="1">${st.tr(lang, "Закрити", "Schließen", "Close", "Закрыть")}</button>
            </div>
          `;
          body.querySelector("#ordOpenAdvCabBtn").onclick = () => { close(); openAdvertiserCabinetModal(ctx, adv ? "cabinet" : "register"); };
          body.querySelector("[data-close-m]").onclick = close;
          return;
        }

        const preCompany = draft.company || (adv ? adv.companyName : (u ? (u.fullName || "") : ""));
        const preContact = draft.contact || (adv ? (adv.email || adv.phone || "") : (u ? (u.email || u.phone || "") : ""));
        const selLoc = selectedPlan ? locPlan(selectedPlan) : { title: st.tr(lang, "Індивідуальний", "Individuell", "Custom", "Индивидуальный"), description: "" };
        const selPrice = selectedPlan ? st.formatCurrencyAmount(selectedCurrency, getPlanPrice(selectedPlan, selectedCurrency)) : "—";

        body.innerHTML = `
          <div class="adv-hero-card">
            <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">
              <strong style="color:var(--coral,#e64a19);font-size:1.02em;">${st.tr(lang,
                "😄 Конкуренти вже тут, а ви ще в роздумах?",
                "😄 Ihre Konkurrenz wirbt schon — worauf warten?",
                "😄 Competitors are already live — why wait?",
                "😄 Конкуренты уже рекламируются — не тормози!"
              )}</strong>
              <button class="secondary-btn" id="ordCabBtn" type="button">🏢 ${adv ? st.escapeHtml(adv.companyName) : st.tr(lang, "Кабінет", "Konto", "Cabinet", "Кабинет")}</button>
            </div>
            <p style="margin:0;font-size:0.86em;color:var(--text-muted);line-height:1.45;">
              ${st.tr(lang,
                "Обирайте валюту (UAH ₴, EUR €, USD $, Bitcoin ₿), натискайте на потрібний тариф та запускайте рекламу на YaHalyava!",
                "Währung wählen (UAH ₴, EUR €, USD $, Bitcoin ₿), Paket anklicken & Werbung auf YaHalyava buchen!",
                "Pick your currency (UAH ₴, EUR €, USD $, Bitcoin ₿), tap a plan card, and launch your ad on YaHalyava!",
                "Выбирайте валюту (UAH ₴, EUR €, USD $, Bitcoin ₿), нажимайте на нужный тариф и запускайте рекламу на YaHalyava!"
              )}
            </p>
          </div>

          <div style="margin:10px 0 6px;">
            <div style="font-size:0.82em;font-weight:800;margin-bottom:6px;color:var(--text-muted);">${st.tr(lang, "Валюта розрахунку", "Währung wählen", "Select Currency", "Валюта оплаты")}</div>
            <div class="tool-chip-row" style="margin:0;">
              ${st.AD_CURRENCIES.map((c) => `
                <button class="cat-chip ${selectedCurrency === c.code ? "is-active" : ""}" data-cur="${st.escapeHtml(c.code)}" type="button">${st.escapeHtml(c.label)}</button>
              `).join("")}
            </div>
          </div>

          <div class="stack-sm">
            ${plans.map((p) => {
              const lp = locPlan(p);
              const isSel = selectedPlan && selectedPlan.id === p.id;
              const unitText = p.durationUnit === "UNLIMITED"
                ? "∞"
                : `${p.durationValue || ""} ${st.labelFromList(st.AD_DURATION_UNITS, p.durationUnit, lang)}`;
              return `
                <div class="adv-plan-card ${isSel ? "is-selected" : ""}" data-plan-id="${st.escapeHtml(p.id)}" role="button" tabindex="0">
                  <div class="adv-plan-top">
                    <span class="adv-plan-title-wrap">
                      ${isSel ? `<span class="adv-plan-check" aria-hidden="true">✓</span>` : ""}
                      <strong>${st.escapeHtml(lp.title)}</strong>
                    </span>
                    <span class="adv-plan-main-price">${st.escapeHtml(st.formatCurrencyAmount(selectedCurrency, getPlanPrice(p, selectedCurrency)))}</span>
                  </div>
                  ${lp.description ? `<p class="adv-plan-desc">${st.escapeHtml(lp.description)}</p>` : ""}
                  <div class="adv-plan-pills">
                    <span class="adv-mini-pill">${st.escapeHtml(st.labelFromList(st.AD_SLOTS, p.slot, lang))}</span>
                    <span class="adv-mini-pill">${st.escapeHtml(unitText)}</span>
                    ${st.AD_CURRENCIES.map((cur) => `
                      <span class="adv-mini-pill ${cur.code === selectedCurrency ? "is-active" : ""}">${st.escapeHtml(st.formatCurrencyAmount(cur.code, getPlanPrice(p, cur.code)))}</span>
                    `).join("")}
                  </div>
                </div>
              `;
            }).join("") || `<p style="color:var(--text-muted);">${st.tr(lang, "Тарифи ще не додані в Адмін-панелі.", "Noch keine Tarife.", "No pricing plans yet.", "Тарифы ещё не добавлены в Админ-панели.")}</p>`}
          </div>

          <div class="menu-sub-divider"></div>
          <h4 style="margin:0 0 8px;">📣 ${st.tr(lang,
            `Оформити замовлення: ${selLoc.title}`,
            `Werbung bestellen: ${selLoc.title}`,
            `Order Ad: ${selLoc.title}`,
            `Оформить рекламу: ${selLoc.title}`
          )}</h4>

          ${!adv ? `
            <div class="adv-signin-banner">
              <div style="font-size:0.84em;line-height:1.4;">
                ${st.tr(lang,
                  "Для історії заявок у кабінеті увійдіть або зареєструйтесь як рекламодавець — або заповніть форму нижче напряму.",
                  "Für die Bestellübersicht melden Sie sich im Werbekonto an — oder senden Sie das Formular direkt.",
                  "Sign in to the Advertiser Cabinet to track your orders — or submit the form directly below.",
                  "Для истории заявок войдите или зарегистрируйтесь в рекламном кабинете — либо заполните форму ниже напрямую."
                )}
              </div>
              <button class="secondary-btn" id="ordSigninBannerBtn" type="button">${st.tr(lang, "Увійти / Реєстрація рекламодавця", "Anmelden / Registrieren", "Sign In / Register", "Вход / Регистрация рекламодателя")}</button>
            </div>
          ` : `
            <div style="font-size:0.85em;font-weight:700;color:var(--emerald);margin-bottom:8px;">
              ${st.escapeHtml(adv.companyName)}${adv.email ? ` (${st.escapeHtml(adv.email)})` : ""} • ${st.escapeHtml(selPrice)}
            </div>
          `}

          <div class="form-grid">
            <div class="form-field">
              <label for="ordCompany">${st.tr(lang, "Компанія / Ім'я *", "Firma / Name *", "Company / Name *", "Компания / Имя *")}</label>
              <input id="ordCompany" type="text" value="${st.escapeHtml(preCompany)}" />
            </div>
            <div class="form-field">
              <label for="ordEmail">${st.tr(lang, "Email / Телефон / Telegram", "E-Mail / Telefon / Telegram", "Email / Phone / Telegram", "Email / Телефон / Telegram")}</label>
              <input id="ordEmail" type="text" value="${st.escapeHtml(preContact)}" placeholder="@username / email" />
            </div>
            <div class="form-field">
              <label for="ordCampaign">${st.tr(lang, "Назва кампанії *", "Kampagnenname *", "Campaign Name *", "Название кампании *")}</label>
              <input id="ordCampaign" type="text" value="${st.escapeHtml(draft.campaignTitle)}" />
            </div>
            <div class="form-field">
              <label for="ordTitle">${st.tr(lang, "Заголовок реклами", "Anzeigen-Überschrift", "Ad Headline", "Заголовок рекламы")}</label>
              <input id="ordTitle" type="text" value="${st.escapeHtml(draft.headline)}" />
            </div>
            <div class="form-field">
              <label for="ordUrl">${st.tr(lang, "Посилання (https://...)", "URL (https://...)", "URL (https://...)", "Ссылка (https://...)")}</label>
              <input id="ordUrl" type="url" placeholder="https://..." value="${st.escapeHtml(draft.url)}" />
            </div>
          </div>
          <div class="form-field">
            <label for="ordBody">${st.tr(lang, "Опис пропозиції", "Anzeigentext", "Ad Description", "Текст предложения")}</label>
            <textarea id="ordBody" rows="2">${st.escapeHtml(draft.body)}</textarea>
          </div>

          <div style="margin:6px 0 8px;">
            ${draftBannerDataUrl ? `<img class="adv-banner-preview" src="${draftBannerDataUrl}" alt="Banner preview" />` : ""}
            <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
              <label class="secondary-btn" style="cursor:pointer;display:inline-flex;align-items:center;gap:6px;">
                🖼️ ${st.tr(lang, "Банер (опціонально)", "Banner wählen (optional)", "Pick Banner (optional)", "Баннер (опционально)")}
                <input id="ordBannerFile" type="file" accept="image/*" hidden />
              </label>
              ${draftBannerDataUrl ? `<button class="secondary-btn" id="ordClearBannerBtn" type="button">✕ ${st.tr(lang, "Прибрати", "Entfernen", "Remove", "Убрать")}</button>` : ""}
            </div>
          </div>

          <div class="adv-note-box">
            ${st.tr(lang,
              "Оплата узгоджується особисто після модерації банера (без прихованих списань). Прямий контакт: waveyaro@gmail.com • Telegram @yahalyavaua.",
              "Die Zahlung wird nach Prüfung direkt abgestimmt (keine versteckten Abbuchungen). Kontakt: waveyaro@gmail.com • Telegram @yahalyavaua.",
              "Payment is arranged directly after ad review (no hidden charges). Direct contact: waveyaro@gmail.com • Telegram @yahalyavaua.",
              "Оплата согласовывается лично после модерации объявления (без скрытых списаний). Прямой контакт: waveyaro@gmail.com • Telegram @yahalyavaua."
            )}
          </div>
          <div class="modal-actions">
            <button class="primary-btn" id="ordSubmitBtn" type="button">${st.tr(lang,
              `Замовити (${selPrice})`,
              `Jetzt buchen (${selPrice})`,
              `Submit Order (${selPrice})`,
              `Заказать (${selPrice})`
            )}</button>
            <button class="secondary-btn" type="button" data-close-m="1">${st.tr(lang, "Закрити", "Schließen", "Close", "Закрыть")}</button>
          </div>
        `;

        body.querySelectorAll("[data-cur]").forEach((b) => {
          b.onclick = () => { syncDraftFromDom(); selectedCurrency = b.dataset.cur; draw(); };
        });
        body.querySelectorAll("[data-plan-id]").forEach((card) => {
          const pick = () => {
            syncDraftFromDom();
            selectedPlanId = card.dataset.planId;
            draw();
          };
          card.onclick = pick;
          card.onkeydown = (e) => {
            if (e.key === "Enter" || e.key === " ") { e.preventDefault(); pick(); }
          };
        });
        body.querySelector("#ordCabBtn").onclick = () => {
          close();
          openAdvertiserCabinetModal(ctx, adv ? "cabinet" : "login");
        };
        const bannerLoginBtn = body.querySelector("#ordSigninBannerBtn");
        if (bannerLoginBtn) {
          bannerLoginBtn.onclick = () => {
            close();
            openAdvertiserCabinetModal(ctx, "login");
          };
        }
        const fileInp = body.querySelector("#ordBannerFile");
        if (fileInp) {
          fileInp.onchange = () => {
            const f = fileInp.files && fileInp.files[0];
            if (!f) return;
            const reader = new FileReader();
            reader.onload = () => {
              syncDraftFromDom();
              draftBannerDataUrl = typeof reader.result === "string" ? reader.result : "";
              draw();
            };
            reader.readAsDataURL(f);
          };
        }
        const clearBannerBtn = body.querySelector("#ordClearBannerBtn");
        if (clearBannerBtn) {
          clearBannerBtn.onclick = () => { syncDraftFromDom(); draftBannerDataUrl = ""; draw(); };
        }
        body.querySelector("[data-close-m]").onclick = close;
        body.querySelector("#ordSubmitBtn").onclick = () => {
          syncDraftFromDom();
          const company = draft.company.trim();
          const campaignTitle = draft.campaignTitle.trim() || draft.headline.trim();
          const headline = draft.headline.trim() || campaignTitle;
          if (!company || !campaignTitle) {
            ctx.showToast(st.tr(lang, "Вкажіть компанію та назву кампанії", "Bitte Firma & Kampagne eingeben", "Enter company and campaign name", "Укажите компанию и название кампании"));
            return;
          }
          const rawUrl = draft.url.trim();
          if (rawUrl && rawUrl !== "https://" && !/^https?:\/\//i.test(rawUrl)) {
            ctx.showToast(st.tr(lang, "Посилання має починатися з https:// або http://", "URL muss mit https:// oder http:// beginnen", "URL must start with https:// or http://", "Ссылка должна начинаться с https:// или http://"));
            return;
          }
          const plan = selectedPlan || { title: selLoc.title, slot: "FEED_INLINE", durationValue: 24, durationUnit: "HOURS", priceUah: "0", priceEur: "0", priceUsd: "0", priceBtc: "0" };
          const price = getPlanPrice(plan, selectedCurrency);
          const orderRecord = {
            id: st.makeId("ord"),
            advertiserId: adv ? adv.id : "",
            companyName: company,
            advertiserEmail: draft.contact.trim(),
            planTitle: selLoc.title || plan.title,
            slot: plan.slot || "FEED_INLINE",
            adTitle: campaignTitle,
            adTextHeadline: headline,
            adTextBody: draft.body.trim(),
            targetUrl: rawUrl === "https://" ? "" : st.safeUrl(rawUrl),
            imageUri: draftBannerDataUrl || "",
            currency: selectedCurrency,
            quotedPrice: String(price || "0"),
            durationValue: Number(plan.durationValue) || 24,
            durationUnit: plan.durationUnit || "HOURS",
            status: "PENDING",
            createdAt: Date.now()
          };
          st.upsertInLocal("adOrders", "id", orderRecord);
          submittedOrder = orderRecord;
          ctx.showToast(st.tr(lang, "Заявку надіслано на модерацію!", "Anfrage gesendet!", "Order sent for review!", "Заявка отправлена на модерацию!"));
          ctx.render({ refreshUser: false, refreshAdmin: true });
          draw();
        };
      }
      draw();
    });
  }

  function openGiveawaysModal(ctx) {
    const st = S();
    const lang = ctx.lang;
    openModal(st.tr(lang, "Активні розіграші YaHalyava", "Aktive Gewinnspiele", "Active Giveaways", "Активные розыгрыши"), (body, close) => {
      function draw() {
        const list = st.getGiveaways().filter((g) => g.isActive !== false);
        const u = ctx.state.currentUser;
        body.innerHTML = `
          <div class="stack-sm">
            ${list.map((g) => {
              const key = g.syncKey || g.id;
              const entries = (st.local.giveawayEntries || []).filter((e) => e.giveawayKey === key);
              const joined = Boolean(u && entries.some((e) =>
                (e.userId != null && u.id != null && String(e.userId) === String(u.id)) ||
                (u.email && e.userEmail && e.userEmail.toLowerCase() === u.email.toLowerCase()) ||
                (!u.email && u.phone && e.contactInfo && e.contactInfo === u.phone)
              ));
              return `
                <div class="tool-result-item">
                  <div class="tool-result-top">
                    <strong>${st.escapeHtml(g.emoji || "🎁")} ${st.escapeHtml(g.title)}</strong>
                    <span class="device-pill">${entries.length} ${st.tr(lang, "учасн.", "Teiln.", "entries", "участн.")}</span>
                  </div>
                  <p style="margin:0;font-size:0.86em;color:var(--text-muted);">${st.escapeHtml(g.prizeDescription || "")}</p>
                  <span style="font-size:0.78em;color:var(--emerald);font-weight:700;">
                    ${g.drawDateLabel ? st.escapeHtml(g.drawDateLabel) : st.tr(lang, "Актуально", "Aktiv", "Active", "Актуально")}
                    ${Number(g.minPointsRequired) > 0 ? ` • ${st.tr(lang, `від ${Number(g.minPointsRequired)} балів`, `ab ${Number(g.minPointsRequired)} Pkt`, `from ${Number(g.minPointsRequired)} pts`, `от ${Number(g.minPointsRequired)} баллов`)}` : ""}
                  </span>
                  ${g.winnerName ? `<div class="reply-box">🏆 ${st.tr(lang, "Переможець", "Gewinner", "Winner", "Победитель")}: <strong>${st.escapeHtml(g.winnerName)}</strong></div>` : ""}
                  <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
                    <button class="${joined ? "secondary-btn" : "primary-btn"}" data-join-gw="${st.escapeHtml(key)}" type="button" ${joined ? "disabled" : ""}>
                      ${joined ? st.tr(lang, "✓ Ви вже берете участь", "✓ Bereits angemeldet", "✓ Already entered", "✓ Вы уже участвуете") : st.tr(lang, "Взяти участь", "Teilnehmen", "Enter Giveaway", "Участвовать")}
                    </button>
                    <button class="secondary-btn" data-ics-gw="${st.escapeHtml(key)}" type="button">📅 ${st.tr(lang, "У календар (.ics)", "Kalender (.ics)", "Calendar (.ics)", "В календарь (.ics)")}</button>
                  </div>
                </div>
              `;
            }).join("") || `<p style="color:var(--text-muted);">${st.tr(lang, "Поки що немає активних розіграшів. Їх можна створити в Адмінці → Люди й бізнес → Розіграші.", "Noch keine Gewinnspiele.", "No active giveaways yet.", "Пока нет активных розыгрышей.")}</p>`}
          </div>
          <div class="modal-actions">
            <button class="secondary-btn" type="button" data-close-m="1">${st.tr(lang, "Закрити", "Schließen", "Close", "Закрыть")}</button>
          </div>
        `;
        body.querySelector("[data-close-m]").onclick = close;
        body.querySelectorAll("[data-join-gw]").forEach((b) => {
          b.onclick = () => {
            if (!ctx.state.currentUser) {
              close();
              ctx.state.nav = "user";
              ctx.showToast(st.tr(lang, "Увійдіть у кабінет користувача для участі", "Bitte zuerst anmelden", "Sign in to enter", "Войдите в кабинет пользователя для участия"));
              ctx.render();
              return;
            }
            const gKey = b.dataset.joinGw;
            const gw = list.find((x) => (x.syncKey || x.id) === gKey);
            const pts = Number(ctx.state.currentUser.bonusPoints) || 0;
            if (gw && Number(gw.minPointsRequired) > pts) {
              ctx.showToast(st.tr(lang,
                `Потрібно мінімум ${gw.minPointsRequired} балів`,
                `Mindestens ${gw.minPointsRequired} Punkte nötig`,
                `Minimum ${gw.minPointsRequired} points required`,
                `Нужно минимум ${gw.minPointsRequired} баллов`
              ));
              return;
            }
            st.upsertInLocal("giveawayEntries", "id", {
              id: st.makeId("gwe"),
              giveawayKey: gKey,
              userId: ctx.state.currentUser.id || "",
              userEmail: ctx.state.currentUser.email || "",
              userName: ctx.state.currentUser.fullName || ctx.state.currentUser.phone || st.tr(lang, "Учасник", "Teilnehmer", "Participant", "Участник"),
              contactInfo: ctx.state.currentUser.phone || ctx.state.currentUser.email || "",
              createdAt: Date.now()
            });
            ctx.showToast(st.tr(lang, "Заявку на участь прийнято!", "Teilnahme bestätigt!", "You're entered!", "Вы участвуете в розыгрыше!"));
            draw();
          };
        });
        body.querySelectorAll("[data-ics-gw]").forEach((b) => {
          b.onclick = () => {
            const gKey = b.dataset.icsGw;
            const gw = list.find((x) => (x.syncKey || x.id) === gKey);
            if (gw && window.YaHalyavaTools && typeof window.YaHalyavaTools.downloadGiveawayIcs === "function") {
              window.YaHalyavaTools.downloadGiveawayIcs(gw);
            }
          };
        });
      }
      draw();
    });
  }

  function openHunterQuizModal(ctx) {
    const st = S();
    const lang = ctx.lang;
    const quizPack = {
      uk: {
        q: [
          { q: "Що ти робиш, коли бачиш безкоштовний пробник кави?", a: ["Беру два — собі й другу", "Читаю склад і відгуки", "Одразу ділюся в чаті"] },
          { q: "Твоя улюблена категорія на YaHalyava?", a: ["Промокоди та знижки", "Розіграші призів", "Тест-драйв новинок"] },
          { q: "Як часто ти перевіряєш нові акції?", a: ["Щоранку з кавою", "Коли щось купую", "Завжди з увімкненими сповіщеннями"] }
        ],
        titles: [
          "Sparfuchs • Козацький Снайпер Промокодів",
          "Gratis-Meister • Агент Безкоштовної Кави",
          "Test-König • Король Тест-Драйвів DE/UA",
          "Rabatt-Jäger • Магістр Розпродажів"
        ]
      },
      de: {
        q: [
          { q: "Was machst du, wenn du eine Gratis-Kaffeeprobe siehst?", a: ["Nehme zwei — für mich und einen Freund", "Lese Zutaten & Bewertungen", "Teile es sofort im Chat"] },
          { q: "Deine Lieblingskategorie auf YaHalyava?", a: ["Gutscheincodes & Rabatte", "Gewinnspiele", "Produkttests"] },
          { q: "Wie oft prüfst du neue Deals?", a: ["Jeden Morgen zum Kaffee", "Wenn ich etwas brauche", "Immer mit Benachrichtigungen"] }
        ],
        titles: [
          "Sparfuchs • Scharfschütze der Gutscheine",
          "Gratis-Meister • Agent des freien Kaffees",
          "Test-König • König der Produkttests",
          "Rabatt-Jäger • Meister der Schnäppchen"
        ]
      },
      en: {
        q: [
          { q: "What do you do when you spot a free coffee sample?", a: ["Grab two — one for me and a friend", "Check ingredients & reviews", "Share it in chat right away"] },
          { q: "Your favorite category on YaHalyava?", a: ["Promo codes & discounts", "Prize giveaways", "Free product testing"] },
          { q: "How often do you check new deals?", a: ["Every morning with coffee", "Whenever I'm shopping", "Always with alerts turned on"] }
        ],
        titles: [
          "Sparfuchs • Promo Code Sniper",
          "Gratis-Meister • Free Coffee Agent",
          "Test-König • King of Product Tests",
          "Rabatt-Jäger • Sale Season Master"
        ]
      },
      ru: {
        q: [
          { q: "Что ты делаешь, когда видишь бесплатный пробник кофе?", a: ["Беру два — себе и другу", "Читаю состав и отзывы", "Сразу делюсь в чате"] },
          { q: "Твоя любимая категория на YaHalyava?", a: ["Промокоды и скидки", "Розыгрыши призов", "Тест-драйв новинок"] },
          { q: "Как часто ты проверяешь новые акции?", a: ["Каждое утро с кофе", "Когда что-то покупаю", "Всегда с включёнными уведомлениями"] }
        ],
        titles: [
          "Sparfuchs • Снайпер Промокодов",
          "Gratis-Meister • Агент Бесплатного Кофе",
          "Test-König • Король Тест-Драйвов DE/UA",
          "Rabatt-Jäger • Магистр Распродаж"
        ]
      }
    };
    const pack = quizPack[lang] || quizPack.uk;
    const questions = pack.q;
    const titles = pack.titles;
    let step = 0;
    let score = 0;
    openModal(st.tr(lang, "🇩🇪 Тест мисливця за шарою", "🇩🇪 Schnäppchenjäger-Quiz", "🇩🇪 Deal Hunter Quiz", "🇩🇪 Тест охотника за халявой"), (body, close) => {
      function draw() {
        if (step >= questions.length) {
          const badge = titles[score % titles.length];
          body.innerHTML = `
            <div style="text-align:center;padding:12px 0;">
              <div style="font-size:2.6em;">🏆</div>
              <h3 style="margin:8px 0 4px;">${st.escapeHtml(badge)}</h3>
              <p style="color:var(--text-muted);margin:0;">${st.tr(lang, "Титул присвоєно! Проходь тест у кабінеті, щоб збирати бонусні бали.", "Titel vergeben! Spiele im Konto weiter für Bonuspunkte.", "Badge earned! Play in your cabinet to collect bonus points.", "Титул присвоен! Проходи тест в кабинете, чтобы собирать бонусные баллы.")}</p>
            </div>
            <div class="modal-actions" style="justify-content:center;">
              <button class="primary-btn" id="quizSaveBtn" type="button">${st.tr(lang, "Забрати титул (+15 балів)", "Speichern (+15 Pkt)", "Claim Badge (+15 pts)", "Забрать титул (+15 баллов)")}</button>
              <button class="secondary-btn" type="button" data-close-m="1">${st.tr(lang, "Закрити", "Schließen", "Close", "Закрыть")}</button>
            </div>
          `;
          body.querySelector("[data-close-m]").onclick = close;
          body.querySelector("#quizSaveBtn").onclick = () => {
            if (ctx.state.currentUser) {
              ctx.awardQuizBadge(badge);
            } else {
              ctx.showToast(st.tr(lang, `Твій титул: ${badge}!`, `Dein Titel: ${badge}!`, `Your badge: ${badge}!`, `Твой титул: ${badge}!`));
            }
            close();
          };
          return;
        }
        const cur = questions[step];
        body.innerHTML = `
          <div style="font-size:0.8em;color:var(--emerald);font-weight:800;">${st.tr(lang, `Питання ${step + 1} / ${questions.length}`, `Frage ${step + 1} / ${questions.length}`, `Question ${step + 1} / ${questions.length}`, `Вопрос ${step + 1} / ${questions.length}`)}</div>
          <h3 style="margin:0;">${st.escapeHtml(cur.q)}</h3>
          <div class="stack-sm">
            ${cur.a.map((opt, idx) => `<button class="menu-list-btn" data-ans="${idx}" type="button">${st.escapeHtml(opt)}</button>`).join("")}
          </div>
        `;
        body.querySelectorAll("[data-ans]").forEach((b) => {
          b.onclick = () => {
            score += Number(b.dataset.ans) + step;
            step += 1;
            draw();
          };
        });
      }
      draw();
    });
  }

  function renderMenu(ctx) {
    const container = document.getElementById("webMenuContainer");
    if (!container) return;
    const st = S();
    const lang = ctx.lang;
    const u = ctx.state.currentUser;
    const catButtons = st.getCategoryButtons().filter((c) => c.isVisible !== false);
    const allMenu = st.getMenuItems().filter((m) => m.isVisible !== false && m.isPublished !== false);
    const topItems = allMenu.filter((m) => !m.parentKey);
    const childrenMap = {};
    allMenu.filter((m) => m.parentKey).forEach((m) => {
      if (!childrenMap[m.parentKey]) childrenMap[m.parentKey] = [];
      childrenMap[m.parentKey].push(m);
    });
    const socials = st.getSocialChannels().filter((s) => s.isVisible !== false);
    const activeGiveaways = st.getGiveaways().filter((g) => g.isActive !== false);

    function catDisplayLabel(cb) {
      const base = (cb.customLabel || "").trim() || ctx.getBuiltInCategoryLabel(cb.categoryKey) || cb.categoryKey;
      return cb.emoji ? `${cb.emoji} ${base}` : base;
    }

    function executeMenuItem(item) {
      const hasRich = Boolean(item.imageUri || item.bodyText || item.actionType === "INFO_PAGE");
      if (item.actionType === "SUBMENU_GROUP") {
        const k = item.syncKey || item.id;
        expandedMenuKeys[k] = expandedMenuKeys[k] === false;
        renderMenu(ctx);
        return;
      }
      if (hasRich && item.actionType !== "EXTERNAL_URL") {
        openMenuInfoModal(item, lang);
        return;
      }
      if (item.actionType === "CATEGORY_FILTER" && item.actionValue) {
        ctx.selectCategory(item.actionValue);
        return;
      }
      if (item.actionType === "SEARCH_QUERY") {
        ctx.applySearch(item.actionValue || "");
        return;
      }
      if (item.actionType === "EXTERNAL_URL") {
        const url = st.safeUrl(item.actionValue);
        if (url) window.open(url, "_blank", "noopener,noreferrer");
        else openMenuInfoModal(item, lang);
        return;
      }
      openMenuInfoModal(item, lang);
    }

    container.innerHTML = `
      <div class="install-card menu-sheet-card">
        <div class="menu-sheet-header">
          <div class="install-hero">
            <img src="icon.svg" alt="YaHalyava" class="brand-logo-lg" />
            <div>
              <h2 style="margin:0;">${st.tr(lang, "Меню та категорії", "Menü & Kategorien", "Menu & Categories", "Меню и категории")}</h2>
              <p style="margin:4px 0 0;color:var(--text-muted);font-size:0.9em;">${st.tr(lang, "Розділи, підменю, сервіси та швидкий перехід", "Bereiche, Untermenüs & Schnellzugriff", "Sections, submenus & quick actions", "Разделы, подменю, сервисы и быстрый переход")}</p>
            </div>
          </div>
          <button class="secondary-btn focusable" id="wmOpenAdminBtn" type="button">🛡️ ${st.tr(lang, "Адмінка", "Admin", "Admin", "Админка")}</button>
        </div>

        <div class="menu-block">
          <div class="menu-block-label">${st.tr(lang, "Кнопки категорій", "Kategorien", "Categories", "Кнопки категорий")}</div>
          <div class="tool-chip-row">
            ${catButtons.map((cb) => `
              <button class="cat-chip focusable ${ctx.state.category === cb.categoryKey ? "is-active" : ""}" data-wm-cat="${st.escapeHtml(cb.categoryKey)}" type="button">
                ${st.escapeHtml(catDisplayLabel(cb))}
              </button>
            `).join("")}
          </div>
        </div>

        <div class="menu-block">
          <div class="menu-block-label">${st.tr(lang, "Розділи та підменю", "Menüpunkte", "Menu Sections", "Разделы и подменю")}</div>
          <div class="stack-sm">
            ${topItems.map((item) => {
              const key = item.syncKey || item.id;
              const kids = childrenMap[key] || [];
              const isExpanded = expandedMenuKeys[key] !== false;
              return `
                <div class="menu-group-card">
                  <button class="menu-list-btn focusable" data-wm-item="${st.escapeHtml(key)}" type="button">
                    <span class="menu-row-ico">${st.escapeHtml(st.menuIconEmoji(item.iconKey))}</span>
                    <span class="menu-row-text">
                      <strong>${st.escapeHtml(item.title)}</strong>
                      ${item.subtitle ? `<small>${st.escapeHtml(item.subtitle)}</small>` : ""}
                    </span>
                    <span class="menu-row-arrow">${item.actionType === "SUBMENU_GROUP" ? (isExpanded ? "▾" : "▸") : "›"}</span>
                  </button>
                  ${kids.length && isExpanded ? `
                    <div class="menu-children-list">
                      ${kids.map((ch) => `
                        <button class="menu-child-btn focusable" data-wm-item="${st.escapeHtml(ch.syncKey || ch.id)}" type="button">
                          <span>${st.escapeHtml(st.menuIconEmoji(ch.iconKey))}</span>
                          <span class="menu-row-text">
                            <strong>${st.escapeHtml(ch.title)}</strong>
                            ${ch.subtitle ? `<small>${st.escapeHtml(ch.subtitle)}</small>` : ""}
                          </span>
                          <span class="menu-row-arrow">›</span>
                        </button>
                      `).join("")}
                    </div>
                  ` : ""}
                </div>
              `;
            }).join("") || `<div class="empty-inline-hint">${st.tr(lang, "Пункти меню можна додати в Адмін-панелі → Меню.", "Menüpunkte im Admin-Bereich hinzufügen.", "Add menu items in Admin → Menu.", "Пункты меню можно добавить в Админ-панели → Меню.")}</div>`}
          </div>
        </div>

        <div class="menu-block">
          <div class="menu-block-label">${st.tr(lang, "Сервіси порталу", "Portal-Funktionen", "Portal Services", "Сервисы портала")}</div>
          <div class="menu-actions-grid">
            <button class="menu-action-tile tile-coral focusable" id="wmUserBtn" type="button">
              <span class="tile-ico">🎁</span>
              <span>
                <strong>${st.tr(lang, "Кабінет користувача", "Benutzerkonto", "User Cabinet", "Кабинет пользователя")}</strong>
                <small>${st.escapeHtml(u ? `${u.fullName} • ${u.bonusPoints || 0} ${st.tr(lang, "балів", "Pkt", "pts", "баллов")}` : st.tr(lang, "Вхід, бонусні бали та свої акції", "Login, Punkte & Deals", "Sign in, points & submissions", "Вход, бонусы и свои акции"))}</small>
              </span>
            </button>

            <button class="menu-action-tile tile-gold focusable" id="wmGiveawaysBtn" type="button">
              <span class="tile-ico">🏆</span>
              <span>
                <strong>${st.tr(lang, "Розіграші подарунків", "Gewinnspiele", "Giveaways", "Розыгрыши подарков")} (${activeGiveaways.length})</strong>
                <small>${st.tr(lang, "Бери участь у розіграшах за бонусні бали", "An Gewinnspielen teilnehmen", "Enter active prize draws", "Участвуй в розыгрышах призов")}</small>
              </span>
            </button>

            <button class="menu-action-tile tile-emerald focusable" id="wmAiBtn" type="button">
              <span class="tile-ico">🤖</span>
              <span>
                <strong>${st.tr(lang, "ІІ-Помічник YaHalyava", "KI-Assistent", "AI Assistant", "ИИ-Помощник YaHalyava")}</strong>
                <small>${st.tr(lang, "Швидкий підбір акцій і промокодів", "Schnelle Deal-Suche", "Quick deal & coupon finder", "Быстрый подбор акций и промокодов")}</small>
              </span>
            </button>

            <button class="menu-action-tile tile-blue focusable" id="wmQuizBtn" type="button">
              <span class="tile-ico">🇩🇪</span>
              <span>
                <strong>${st.tr(lang, "Тест мисливця за шарою", "Schnäppchen-Quiz", "Deal Hunter Quiz", "Тест охотника за халявой")}</strong>
                <small>${st.tr(lang, "Отримай німецький титул та +15 балів", "Titel & +15 Punkte", "Earn a German title & +15 pts", "Получи немецкий титул и +15 баллов")}</small>
              </span>
            </button>

            <button class="menu-action-tile focusable" id="wmFeedbackBtn" type="button">
              <span class="tile-ico">💬</span>
              <span>
                <strong>${st.tr(lang, "Повідомити про помилку / Ідея", "Feedback / Idee", "Bug Report / Idea", "Сообщить об ошибке / Идея")}</strong>
                <small>${st.tr(lang, "Прямий зв'язок з командою та статус", "Direkter Kontakt zum Team", "Direct message to the team", "Прямая связь с командой")}</small>
              </span>
            </button>

            <button class="menu-action-tile tile-yagame focusable" id="wmYaGameBtn" type="button">
              <img class="yagame-tile-logo" src="assets/yagame-logo.png?v=1" alt="" aria-hidden="true" />
              <span>
                <strong>${st.tr(lang, "YaGame — Перепочинь!", "YaGame — Kurz abschalten!", "YaGame — Take Five!", "YaGame — Передохни!")}</strong>
                <small>${st.tr(lang, "Безкоштовна гра офлайн — Київські пригоди", "Gratis Offline-Spiel — Kiew-Abenteuer", "Free offline game — Kyiv Adventures", "Бесплатная игра офлайн — приключения в Киеве")}</small>
              </span>
            </button>

            <button class="menu-action-tile focusable" id="wmAdOrderBtn" type="button">
              <span class="tile-ico">📣</span>
              <span>
                <strong>${st.tr(lang, "Замовити рекламу", "Werbung buchen", "Advertise With Us", "Заказать рекламу")}</strong>
                <small>${st.tr(lang, "Прайс у UAH, EUR, USD, BTC", "Preise in UAH, EUR, USD, BTC", "Pricing in UAH, EUR, USD, BTC", "Прайс в UAH, EUR, USD, BTC")}</small>
              </span>
            </button>
          </div>
        </div>

        ${socials.length ? `
          <div class="menu-block">
            <div class="menu-block-label">${st.tr(lang, "Соцмережі та месенджери", "Socials & Messenger", "Socials & Messengers", "Соцсети и мессенджеры")}</div>
            <div class="tool-chip-row">
              ${socials.map((soc) => {
                const url = st.safeUrl(soc.url);
                const badge = soc.callsOnly || soc.channelType === "CALL_ONLY_MESSENGER" ? " 📞" : "";
                if (url) {
                  return `<a class="social-pill-link focusable" href="${st.escapeHtml(url)}" target="_blank" rel="noopener noreferrer">${st.escapeHtml(st.socialPlatformEmoji(soc.platformKey))} ${st.escapeHtml(soc.title)}${badge}</a>`;
                }
                return `<span class="social-pill-link">${st.escapeHtml(st.socialPlatformEmoji(soc.platformKey))} ${st.escapeHtml(soc.title)}${badge}</span>`;
              }).join("")}
            </div>
          </div>
        ` : ""}

        <div class="install-grid">
          <div class="device-guide-box">
            <h3 style="margin:0 0 6px;">${st.tr(lang, "Android Додаток (APK)", "Android-App (APK)", "Android App (APK)", "Android Приложение (APK)")}</h3>
            <p style="margin:0 0 10px;color:var(--text-muted);font-size:0.86em;">${st.tr(lang, "Завантажте актуальний APK напряму без Google Play.", "Aktuelle APK direkt laden.", "Download the latest APK directly.", "Скачайте актуальный APK напрямую без Google Play.")}</p>
            <a class="primary-btn focusable" href="https://github.com/waveyaro/YaHalyva-App/releases/latest/download/YaHalyava.apk" target="_blank" rel="noopener noreferrer">
              ${st.tr(lang, "Завантажити YaHalyava.apk", "YaHalyava.apk laden", "Download YaHalyava.apk", "Скачать YaHalyava.apk")}
            </a>
          </div>

          <div class="device-guide-box">
            <h3 style="margin:0 0 6px;">${st.tr(lang, "Вигляд екрана", "Ansicht", "Display Mode", "Вид экрана")}</h3>
            <div class="menu-mode-buttons" style="margin-bottom:10px;">
              <button class="mode-chip focusable ${ctx.state.deviceMode === "auto" ? "is-active" : ""}" data-wm-mode="auto" type="button">Auto</button>
              <button class="mode-chip focusable ${ctx.state.deviceMode === "mobile" ? "is-active" : ""}" data-wm-mode="mobile" type="button">${st.tr(lang, "Смартфон", "Mobil", "Mobile", "Смартфон")}</button>
              <button class="mode-chip focusable ${ctx.state.deviceMode === "pc" ? "is-active" : ""}" data-wm-mode="pc" type="button">${st.tr(lang, "ПК", "PC", "PC", "ПК")}</button>
              <button class="mode-chip focusable ${ctx.state.deviceMode === "tv" ? "is-active" : ""}" data-wm-mode="tv" type="button">TV</button>
            </div>
            <div class="menu-mode-buttons">
              <button class="secondary-btn focusable" id="wmSyncBtn" type="button">${st.tr(lang, "Оновити акції", "Aktualisieren", "Refresh Deals", "Обновить акции")}</button>
              <button class="secondary-btn focusable" id="wmCopyBtn" type="button">${st.tr(lang, "Копіювати посилання", "Link kopieren", "Copy Link", "Копировать ссылку")}</button>
            </div>
          </div>
        </div>
      </div>
    `;

    container.querySelector("#wmOpenAdminBtn").onclick = () => { ctx.state.nav = "admin"; ctx.render(); };
    container.querySelector("#wmUserBtn").onclick = () => { ctx.state.nav = "user"; ctx.render(); };
    container.querySelector("#wmGiveawaysBtn").onclick = () => openGiveawaysModal(ctx);
    container.querySelector("#wmAiBtn").onclick = () => ctx.openAdvisor();
    container.querySelector("#wmQuizBtn").onclick = () => openHunterQuizModal(ctx);
    container.querySelector("#wmFeedbackBtn").onclick = () => openFeedbackModal(ctx);
    const wmYaGameBtn = container.querySelector("#wmYaGameBtn");
    if (wmYaGameBtn) wmYaGameBtn.onclick = () => { ctx.state.nav = "yagame"; ctx.render(); window.scrollTo({ top: 0, behavior: "smooth" }); };
    container.querySelector("#wmAdOrderBtn").onclick = () => openAdPricingModal(ctx);
    container.querySelector("#wmSyncBtn").onclick = () => ctx.syncNow();
    container.querySelector("#wmCopyBtn").onclick = () => ctx.copySiteLink();
    container.querySelectorAll("[data-wm-mode]").forEach((b) => {
      b.onclick = () => ctx.setDeviceMode(b.dataset.wmMode);
    });
    container.querySelectorAll("[data-wm-cat]").forEach((b) => {
      b.onclick = () => ctx.selectCategory(b.dataset.wmCat);
    });
    container.querySelectorAll("[data-wm-item]").forEach((b) => {
      b.onclick = () => {
        const hit = allMenu.find((m) => (m.syncKey || m.id) === b.dataset.wmItem);
        if (hit) executeMenuItem(hit);
      };
    });
  }

  window.YaHalyavaMenu = {
    openModal,
    renderAdBannerElement,
    renderGoogleAdElement,
    openMenuInfoModal,
    openFeedbackModal,
    openAdPricingModal,
    openAdvertiserCabinetModal,
    getCurrentAdvertiser,
    openGiveawaysModal,
    openHunterQuizModal,
    renderMenu
  };
})();
