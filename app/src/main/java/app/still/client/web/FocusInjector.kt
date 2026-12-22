package app.still.client.web

import app.still.client.data.FocusSettings

/**
 * Generates the CSS and JavaScript injected into Instagram web pages to
 * enforce a true OLED dark appearance and strip distracting UI elements.
 *
 * Authentication, 2FA, challenge, and consent screens are intentionally left
 * untouched (apart from OLED background color) so sign-in flows never break.
 */
object FocusInjector {

    fun buildScript(settings: FocusSettings, isLoggedIn: Boolean = RouteGuard.isLoggedIn()): String {
        val css = buildCss(settings, isLoggedIn)
            .replace("\\", "\\\\")
            .replace("`", "\\`")
            .replace("$", "\\$")

        val hideSeenJs = if (settings.hideReadReceipts) "true" else "false"
        val hideClutterJs = if (settings.hideReelCountsAndComments) "true" else "false"
        val loggedInJs = if (isLoggedIn) "true" else "false"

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

              // Force dark background cleanly without breaking auth layouts
              document.documentElement.classList.add('_aa4d');
              document.documentElement.style.backgroundColor = '#000000';
              if (document.body) {
                document.body.style.backgroundColor = '#000000';
              }

              // Track login state from native CookieManager (sessionid is HttpOnly)
              window.__stillLoggedIn = $loggedInJs;

              const AUTH_PREFIXES = [
                '/accounts/',
                '/challenge',
                '/consent',
                '/privacy/',
                '/oauth',
                '/auth_platform',
                '/fxcal',
                '/checkpoint',
                '/login'
              ];
              const APP_PREFIXES = ['/direct', '/reels', '/reel/'];

              function isAuthPath(path) {
                return AUTH_PREFIXES.some(prefix => path.startsWith(prefix));
              }

              function enforceRoute() {
                const path = window.location.pathname || '/';
                // Never interrupt login, 2FA, challenge, or unauthenticated flows
                if (!window.__stillLoggedIn || isAuthPath(path)) return;

                const isAllowed = APP_PREFIXES.some(prefix => path.startsWith(prefix));
                if (!isAllowed) {
                  // Small delay lets Instagram finish writing post-login state/cookies
                  clearTimeout(window.__stillRedirectTimer);
                  window.__stillRedirectTimer = setTimeout(() => {
                    const currentPath = window.location.pathname || '/';
                    if (window.__stillLoggedIn && !isAuthPath(currentPath) && !APP_PREFIXES.some(p => currentPath.startsWith(p))) {
                      window.location.replace('${RouteGuard.INBOX_URL}');
                    }
                  }, 350);
                }
              }

              function scrubDistractions() {
                const path = window.location.pathname || '/';
                // Never hide elements on login / 2FA / consent / challenge pages
                if (!window.__stillLoggedIn || isAuthPath(path)) return;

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

                if ($hideClutterJs && path.startsWith('/reel')) {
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

                // Hide only standalone "Open app" / "Use the app" buttons (never parent sections/dialogs)
                document.querySelectorAll('a[href*="play.google.com"], button').forEach(el => {
                  const t = (el.textContent || '').trim().toLowerCase();
                  if (t === 'open app' || t === 'use the app' || t === 'get app') {
                    el.style.display = 'none';
                  }
                });
              }

              if (!window.__stillInstalled) {
                window.__stillInstalled = true;

                const origPush = history.pushState;
                history.pushState = function() {
                  origPush.apply(this, arguments);
                  setTimeout(() => { enforceRoute(); scrubDistractions(); }, 150);
                };
                const origReplace = history.replaceState;
                history.replaceState = function() {
                  origReplace.apply(this, arguments);
                  setTimeout(() => { enforceRoute(); scrubDistractions(); }, 150);
                };
                window.addEventListener('popstate', () => {
                  setTimeout(() => { enforceRoute(); scrubDistractions(); }, 150);
                });

                const observer = new MutationObserver(() => scrubDistractions());
                observer.observe(document.documentElement, { childList: true, subtree: true });
              }

              enforceRoute();
              scrubDistractions();
            })();
        """.trimIndent()
    }

    private fun buildCss(settings: FocusSettings, isLoggedIn: Boolean): String {
        val baseCss = """
            /* True OLED Black baseline */
            html, body {
              background-color: #000000 !important;
            }
            :root {
              --still-accent: ${settings.accentTone.hex};
            }
            ::-webkit-scrollbar {
              display: none !important;
              width: 0 !important;
              height: 0 !important;
            }
        """.trimIndent()

        // Keep login/auth screens completely clean of distraction-hiding selectors
        if (!isLoggedIn) {
            return baseCss
        }

        val onlineCss = if (settings.hideOnlineDots) {
            """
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
            $baseCss

            main, section, header, footer, nav,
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

            $onlineCss
            $storiesCss
            $reelsClutterCss
            $monoCss
        """.trimIndent()
    }
}
