<template>
  <div class="layout">
    <header>
      <strong>GrantOps Ledger</strong>
      <nav>
        <router-link to="/">Rounds</router-link>
      </nav>
    </header>
    <main>
      <router-view />
    </main>
  </div>
</template>

<style>
:root {
  --bg: #0f1419;
  --fg: #e7ecf1;
  --accent: #3d9a6a;
  --muted: #8b98a5;
}
* { box-sizing: border-box; }
body {
  margin: 0;
  font-family: "IBM Plex Sans", "Segoe UI", sans-serif;
  background: radial-gradient(1200px 600px at 10% -10%, #1b2a22, var(--bg));
  color: var(--fg);
}
.layout { min-height: 100vh; }
header {
  display: flex;
  gap: 1.5rem;
  align-items: center;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid #243039;
}
header a { color: var(--muted); text-decoration: none; }
header a.router-link-active { color: var(--accent); }
main { padding: 1.5rem; }
</style>
