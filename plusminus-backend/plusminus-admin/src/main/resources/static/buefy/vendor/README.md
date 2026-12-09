# Vendored admin page assets

`buefy/index.mustache` used to load these from unpkg, cdnjs and jsdelivr. They are served from here
instead, so the admin page renders - and its browser test passes - without internet access.

Every file was downloaded from the CDN and checked against the `integrity` hash the template carried
for it, so the bytes are the ones the page used to load:

| File | Package | Source | sha384 (base64) |
| --- | --- | --- | --- |
| `buefy.min.css` | buefy 0.8.20 | jsdelivr | `slg9bj+h8/1ULXIpm0xlrgRgVJeW7637CVaI0S1jGQvX4S6fBKlFfy9HCanJejd4` |
| `buefy.min.js` | buefy 0.8.20 | jsdelivr | `qjY6axZdefffnzfi3bo2qprYir9hrhtzbjTP6JVKxabGtk1z+KuH6Ww/XzIJRqQj` |
| `vue.js` | vue 2.6.10 (full build, `dist/vue.js`) | jsdelivr | `9u9lzb/hr8e14GLHe5TEOrTiH3Qtw5DX2Zw9X/g7cqj81W2McEMx5CKOszxdb8jg` |
| `vue-resource.js` | vue-resource 1.5.1 | jsdelivr | `hLzbDCl8NQhPSM4RaGXpfed+ihkiZc6a3yUwVFeTEtwnzeAFh80h/h5ouVI2M2HG` |
| `JSOG.js` | jsog 1.0.7 | jsdelivr | `ijzLmP5T0xyADIO5GyHPPUMZgSo6HAjsL28mmNZIT7zEQf0X6Np+XIo03tPYoaKx` |
| `materialdesignicons/css/materialdesignicons.min.css` | MaterialDesign-Webfont 2.5.94 | cdnjs | `rb4irtQ33JtgUicA4EN5VyBpKudjece2PH/kxKGamg3grJmkghrFNWtI+In7GFwB` |

The icon stylesheet is the one file that differs from upstream: only the `woff2` and `woff` webfonts
are shipped, so its `@font-face` no longer lists the `eot`, `ttf` and `svg` sources, which would 404
offline. The layout keeps the `css/` and `fonts/` folders the stylesheet's relative urls expect.

To update a file, download the same path from the CDN and replace it - there is no build step.
