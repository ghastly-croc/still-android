package app.still.client.web

import app.still.client.data.FocusSettings

/**
 * Generates the CSS and JavaScript injected into Instagram web pages to
 * enforce a true OLED dark appearance and strip distracting UI elements.
 *
 * Instagram periodically updates its obfuscated CSS class names, so selectors
 * rely primarily on semantic attributes (`href`, `aria-label`, `role`).
 */
object FocusInjector {

    fun buildScript(settings: FocusSettings): String {
        val css = buildCss(settings)
            .replace("\\", "\\\\")
            .replace("`", "\\`")
            .replace("$", "\\$")

        val hideSeenJs = if (settings.hideReadReceipts) "true" else "false"
        val hideClutterJs = if (settings.hideReelCountsAndComments) "true" else "false"

        return """
            (function() {
              const STYLE_ID = 'still-focus-style';
              let styleEl = document.getElementById(STYLE_ID);
              if (!styleEl) {
                styleEl = document.createElement('style');
                styleEl.id = STYLE_ID;
                document.head.appendChild(styleEl);
              }
              styleEl.textContent = `$css`;

              // Force Instagram web dark color scheme
              document.documentElement.classList.add('_aa4d');
              document.documentElement.style.backgroundColor = '#000000';
              if (document.body) {
                document.body.style.backgroundColor = '#000000';
              }

              // SPA route guard: redirect disallowed routes back to inbox
              const ALLOWED = ['/direct', '/reels', '/reel/', '/accounts/login', '/accounts/onetap', '/challenge', '/consent', '/oauth'];
              function enforceRoute() {
                const path = window.location.pathname || '/';
                const isAllowed = ALLOWED.some(prefix => path.startsWith(prefix));
                if (!isAllowed) {
                  window.location.replace('${RouteGuard.INBOX_URL}');
                }
              }

              // Soft DOM cleanup for elements without stable CSS selectors
              function scrubDistractions() {
                if ($hideSeenJs) {
                  document.querySelectorAll('span, div').forEach(el => {
                    if (el.children.length === 0) {
                      const txt = (el.textContent || '').trim();
                      if (txt === 'Seen' || txt.startsWith('Seen ')) {
                        el.style.display = 'none';
                      }
                    }
                  });
                }

                if ($hideClutterJs && window.location.pathname.startsWith('/reel')) {
                  // Hide numeric engagement counts next to icons on Reels
                  document.querySelectorAll('span').forEach(el => {
                    if (el.children.length === 0) {
                      const txt = (el.textContent || '').trim();
                      if (/^\d{1,3}(,\d{3})*(\.\d+)?[KMB]?$/.test(txt)) {
                        const parent = el.closest('div[role="button"], button');
                        if (parent && (parent.getAttribute('aria-label') || '').match(/like|comment|share/i) === null) {
                          el.style.display = 'none';
                        }
                      }
                    }
                  });
                }

                // Hide "Open in app" / promo banners
                document.querySelectorAll('a[href*="play.google.com"], button').forEach(el => {
                  const t = (el.textContent || '').trim().toLowerCase();
                  if (t === 'open app' || t === 'use the app' || t === 'get app') {
                    const bar = el.closest('div[role="dialog"], header, section');
                    if (bar) bar.style.display = 'none';
                    else el.style.display = 'none';
                  }
                });
              }

              if (!window.__stillInstalled) {
                window.__stillInstalled = true;

                const origPush = history.pushState;
                history.pushState = function() {
                  origPush.apply(this, arguments);
                  setTimeout(() => { enforceRoute(); scrubDistractions(); }, 100);
                };
                const origReplace = history.replaceState;
                history.replaceState = function() {
                  origReplace.apply(this, arguments);
                  setTimeout(() => { enforceRoute(); scrubDistractions(); }, 100);
                };
                window.addEventListener('popstate', () => {
                  setTimeout(() => { enforceRoute(); scrubDistractions(); }, 100);
                });

                const observer = new MutationObserver(() => scrubDistractions());
                observer.observe(document.documentElement, { childList: true, subtree: true });
              }

              enforceRoute();
              scrubDistractions();
            })();
        """.trimIndent()
    }

    private fun buildCss(settings: FocusSettings): String {
        val onlineCss = if (settings.hideOnlineDots) {
            """
            /* Hide green online activity dots */
            div[aria-label*="Active now" i],
            span[aria-label*="Active now" i],
            div[style*="rgb(66, 183, 42)"],
            div[style*="#42b72a"],
            div[style*="#25d366"] {
              display: none !important;
            }
            """.trimIndent()
        } else ""

        val storiesCss = if (settings.hideStoriesAndNotes) {
            """
            /* Hide Stories tray, Notes carousel, and Home/Explore links */
            a[href="/explore/"],
            a[href="/explore"],
            a[href="/"],
            div[aria-label*="Stories" i],
            div[aria-label*="Note" i][role="button"],
            section[role="region"] ul {
              display: none !important;
            }
            """.trimIndent()
        } else ""

        val reelsClutterCss = if (settings.hideReelCountsAndComments) {
            """
            /* Hide comment button, like counts, and audio remix badges on Reels */
            button[aria-label*="Comment" i],
            div[role="button"][aria-label*="Comment" i],
            svg[aria-label*="Comment" i],
            button[aria-label*="More" i] {
              opacity: 0.25;
            }
            svg[aria-label*="Comment" i],
            div[role="button"][aria-label*="View all" i] {
              display: none !important;
            }
            """.trimIndent()
        } else ""

        val monoCss = if (settings.monochromeReels) {
            """
            video {
              filter: grayscale(1) contrast(1.06) !important;
            }
            """.trimIndent()
        } else {
            """
            video {
              filter: none !important;
            }
            """.trimIndent()
        }

        return """
            /* True OLED Black baseline */
            html, body, main, section, header, footer, nav,
            div[role="main"], div[role="navigation"] {
              background-color: #000000 !important;
            }

            /* Hide Instagram's native bottom/side nav — replaced by Still's native Compose bar */
            nav[role="navigation"],
            div[role="tablist"] a[href="/"],
            div[role="tablist"] a[href="/explore/"],
            a[href^="/notifications"],
            a[href*="create"] {
              display: none !important;
            }

            /* Remove red notification dots */
            div[aria-label*="notification" i] span {
              background-color: transparent !important;
            }

            /* Accent highlight for inputs/focus states */
            :root {
              --still-accent: ${settings.accentTone.hex};
            }

            /* Smooth, minimal scrollbars */
            ::-webkit-scrollbar {
              display: none !important;
              width: 0 !important;
              height: 0 !important;
            }

            $onlineCss
            $storiesCss
            $reelsClutterCss
            $monoCss
        """.trimIndent()
    }
}
