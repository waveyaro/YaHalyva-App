<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  xmlns:atom="http://www.w3.org/2005/Atom">

  <xsl:output method="html" version="1.0" encoding="UTF-8" indent="yes" />

  <xsl:template match="/">
    <html lang="uk">
      <head>
        <meta charset="UTF-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
        <title>
          <xsl:value-of select="/rss/channel/title" />
          <xsl:text> — RSS-стрічка</xsl:text>
        </title>
        <style type="text/css">
          * { box-sizing: border-box; }
          body {
            margin: 0;
            padding: 20px 14px 48px;
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Arial, sans-serif;
            background: #fdf6ef;
            color: #1f2937;
            line-height: 1.5;
          }
          .wrap {
            max-width: 820px;
            margin: 0 auto;
          }
          .hero {
            background: #ffffff;
            border: 1px solid #f2dcc9;
            border-radius: 18px;
            padding: 22px 22px 20px;
            margin-bottom: 18px;
            box-shadow: 0 6px 20px rgba(245, 91, 50, 0.08);
          }
          .hero-top {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: space-between;
            gap: 12px;
            margin-bottom: 10px;
          }
          .badge {
            display: inline-block;
            background: #f55b32;
            color: #ffffff;
            font-weight: 700;
            font-size: 12px;
            letter-spacing: 0.06em;
            padding: 4px 10px;
            border-radius: 999px;
          }
          .back-link {
            display: inline-block;
            text-decoration: none;
            color: #b43918;
            background: #fff1ea;
            border: 1px solid #f6c4b3;
            border-radius: 10px;
            padding: 7px 14px;
            font-size: 14px;
            font-weight: 600;
          }
          .back-link:hover {
            background: #ffe3d6;
          }
          h1 {
            margin: 6px 0 8px;
            font-size: 24px;
            line-height: 1.25;
            color: #14243d;
          }
          .lead {
            margin: 0 0 14px;
            color: #4b5563;
            font-size: 15px;
          }
          .info-box {
            background: #fff7f1;
            border: 1px dashed #f3b59f;
            border-radius: 12px;
            padding: 12px 14px;
            font-size: 13.5px;
            color: #5b3324;
          }
          .feed-row {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            margin-top: 10px;
            align-items: center;
          }
          .feed-url {
            flex: 1 1 240px;
            padding: 8px 10px;
            border: 1px solid #e5d2c5;
            border-radius: 8px;
            background: #ffffff;
            font-family: Consolas, Menlo, monospace;
            font-size: 13px;
            color: #14243d;
          }
          .copy-btn {
            padding: 8px 14px;
            border: 0;
            border-radius: 8px;
            background: #f55b32;
            color: #ffffff;
            font-weight: 600;
            font-size: 13.5px;
            cursor: pointer;
          }
          .copy-btn:hover {
            background: #df4820;
          }
          .meta-bar {
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            gap: 8px;
            margin: 0 4px 12px;
            font-size: 13px;
            color: #6b7280;
          }
          .card {
            background: #ffffff;
            border: 1px solid #eddccf;
            border-radius: 14px;
            padding: 16px 18px;
            margin-bottom: 12px;
            box-shadow: 0 2px 8px rgba(20, 36, 61, 0.04);
          }
          .card-head {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 8px;
            margin-bottom: 6px;
          }
          .cat {
            display: inline-block;
            font-size: 11.5px;
            font-weight: 700;
            color: #0d5e59;
            background: #e2f5f2;
            border-radius: 999px;
            padding: 2px 9px;
          }
          .date {
            font-size: 12.5px;
            color: #6b7280;
          }
          .card h2 {
            margin: 2px 0 8px;
            font-size: 18px;
            line-height: 1.3;
          }
          .card h2 a {
            color: #14243d;
            text-decoration: none;
          }
          .card h2 a:hover {
            color: #d9461f;
            text-decoration: underline;
          }
          .desc {
            margin: 0 0 10px;
            font-size: 14.5px;
            color: #374151;
            word-wrap: break-word;
          }
          .open-link {
            display: inline-block;
            font-size: 13.5px;
            font-weight: 600;
            color: #d9461f;
            text-decoration: none;
          }
          .open-link:hover {
            text-decoration: underline;
          }
          .footer {
            text-align: center;
            margin-top: 22px;
            font-size: 13px;
            color: #6b7280;
          }
          .footer a {
            color: #b43918;
            text-decoration: none;
            font-weight: 600;
          }
        </style>
      </head>
      <body>
        <div class="wrap">
          <div class="hero">
            <div class="hero-top">
              <span class="badge">RSS 2.0 • YaHalyava</span>
              <a class="back-link" href="https://yahalyva.pp.ua/">&#8592; На сайт yahalyva.pp.ua</a>
            </div>
            <h1>
              <xsl:value-of select="/rss/channel/title" />
            </h1>
            <p class="lead">
              <xsl:value-of select="/rss/channel/description" />
            </p>
            <div class="info-box">
              <strong>Це RSS-стрічка для програм-читалок</strong> (Feedly, Inoreader, Telegram-ботів та інших сервісів).
              Щоб автоматично отримувати свіжі акції, скопіюйте посилання нижче та додайте його у вашу RSS-читалку.
              <div class="feed-row">
                <input id="rssFeedInput" class="feed-url" type="text" readonly="readonly" value="https://yahalyva.pp.ua/rss.xml" onclick="this.select();" />
                <button id="copyRssBtn" type="button" class="copy-btn" onclick="copyRssFeed(this);">Скопіювати посилання</button>
              </div>
            </div>
          </div>

          <div class="meta-bar">
            <span>
              Публікацій у стрічці: <strong><xsl:value-of select="count(/rss/channel/item)" /></strong>
            </span>
            <span>
              Оновлено: <xsl:value-of select="/rss/channel/lastBuildDate" />
            </span>
          </div>

          <xsl:for-each select="/rss/channel/item">
            <article class="card">
              <div class="card-head">
                <xsl:if test="string-length(category) &gt; 0">
                  <span class="cat">
                    <xsl:choose>
                      <xsl:when test="category = 'GUTSCHEINE'">Промокоди та знижки</xsl:when>
                      <xsl:when test="category = 'GEWINNSPIELE'">Розіграші</xsl:when>
                      <xsl:when test="category = 'PRODUKTTESTS'">Тест товарів</xsl:when>
                      <xsl:when test="category = 'HUMANITARIAN'">Гуманітарна допомога</xsl:when>
                      <xsl:otherwise><xsl:value-of select="category" /></xsl:otherwise>
                    </xsl:choose>
                  </span>
                </xsl:if>
                <span class="date">
                  <xsl:value-of select="pubDate" />
                </span>
              </div>
              <h2>
                <xsl:choose>
                  <xsl:when test="starts-with(link, 'https://') or starts-with(link, 'http://')">
                    <a rel="noopener noreferrer">
                      <xsl:attribute name="href">
                        <xsl:value-of select="link" />
                      </xsl:attribute>
                      <xsl:value-of select="title" />
                    </a>
                  </xsl:when>
                  <xsl:otherwise>
                    <xsl:value-of select="title" />
                  </xsl:otherwise>
                </xsl:choose>
              </h2>
              <p class="desc">
                <xsl:value-of select="description" />
              </p>
              <xsl:if test="starts-with(link, 'https://') or starts-with(link, 'http://')">
                <a class="open-link" rel="noopener noreferrer">
                  <xsl:attribute name="href">
                    <xsl:value-of select="link" />
                  </xsl:attribute>
                  <xsl:text>Відкрити пропозицію &#8594;</xsl:text>
                </a>
              </xsl:if>
            </article>
          </xsl:for-each>

          <div class="footer">
            <p>
              YaHalyava &#8226; <a href="https://yahalyva.pp.ua/">Головна сторінка сайту</a>
            </p>
          </div>
        </div>
        <script type="text/javascript">
          function copyRssFeed(btn) {
            var input = document.getElementById('rssFeedInput');
            if (!input) { return; }
            input.focus();
            input.select();
            try {
              var ok = document.execCommand('copy');
              if (ok) {
                btn.textContent = 'Скопійовано!';
                window.setTimeout(function () { btn.textContent = 'Скопіювати посилання'; }, 2200);
              }
            } catch (e) {}
          }
        </script>
      </body>
    </html>
  </xsl:template>
</xsl:stylesheet>
