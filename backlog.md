# Backlog: Haul, an open end-to-end marketplace storefront

> Role of this document: the product backlog. **One file per item in
> [`docs/backlog/`](docs/backlog/)** — `B-NN-<slug>.md`. What lives here is the index (generated)
> and everything that is not an item: the goal, the stages, and the decisions.
>
> New item: copy [`docs/templates/backlog-item.md`](docs/templates/backlog-item.md), take the next
> free `B-NN`, and run `make fix` after editing.

## Goal

A shopper on the public stand finds a product, buys it from two sellers in one order, watches it
arrive and returns part of it — and every step runs on the stack this project exists to show:
Ktor, kompot, petich, shildik, Compose Multiplatform in the browser. The order of work follows what
everything else compiles against: the skeleton and the two components every screen uses, then the
browse half, then the money half, then the account and the loyalty layer, then the stand.

Why it is built this way is in [research-architecture](docs/research/research-architecture.md);
read it before taking an item.

## Stages

A stage is a field on the item, not a directory.

| Stage id | Stage | What it is |
|---|---|---|
| `stage-1-skeleton` | Skeleton | the repository builds, the docs check passes, the canvas is complete, the theme and the first components render |
| `stage-2-browse` | Browse | home, category and product screens from the server on the seed, against the canvas |
| `stage-3-search` | Search | search and autocomplete |
| `stage-4-cart` | Cart and sign-in | guest cart, sign-in, merge, cart screen |
| `stage-5-order` | Checkout and orders | placement, the saga, simulators, the order screen |
| `stage-6-account` | Account | overview, history, Saved, price drops, returns |
| `stage-7-reviews` | Reviews | reviews and questions |
| `stage-8-loyalty` | Loyalty | Plus, points, Haul Pay, recommendations |
| `stage-9-ship` | Ship | the end-to-end suite, the chart and the stand, observability, first-load numbers |
| `stage-10-review` | Review | what a walk through the live stand found: controls that do nothing, behaviour that is wrong or surprising, placeholders |
| `stage-11-qa` | QA | the full QA pass after v0.3.0: a guest walk of the stand, a signed-in walk of a local stand, and a code audit |
| `stage-12-qa-run` | QA run | what the catalogue's runs (`docs/qa/runs/`) found failing, from the first, v0.4.0, on |
| `stage-13-web-habits` | Web habits | what a browser's page does and the canvas did not: words that select and copy, the right button's menu (B-154) |
| `stage-14-motion` | Motion | the page moves where the canvas is still — arrival, hover, press, opening, loading — and rests exactly as the canvas draws it (B-158) |
| `stage-15-showcase` | Showcase | the stand shows the stack it is built on: it says it is a demo, a visitor reaches the money half, the machinery is visible, the numbers are measured (B-159…B-181) |
| `stage-16-mutation` | Mutation trial | what running a mutation tool (kaputt) over the server found wrong in the build and the tests (B-182…) |

## Marks

`[ ]` open · `[~]` in progress · `[x]` done · `[?]` open question · `[-]` dropped

<!-- BEGIN INDEX -->

## Open (3)

| Task | | Priority | Size | Blocked by |
|---|---|---|---|---|
| [B-187](docs/backlog/B-187-the-login-timeout-on-a-busy-runner.md) `[ ]` | fix(server): the driver's login timeout leaves room for a busy runner | P2 | S | - |
| [B-156](docs/backlog/B-156-walk-the-selection-on-a-phone.md) `[ ]` | chore: walk the selection and its toolbar on a phone | P3 | S | B-155 |
| [B-192](docs/backlog/B-192-every-connection-is-bounded-under-test.md) `[ ]` | test(server): every connection the server opens is bounded under test, not only the requests' pool | P3 | S | - |

## Closed (189)

**Skeleton**

- [B-01](docs/backlog/B-01-canvas-per-the-design-briefs-static.md) `[x]` - design: canvas per the design briefs — static artboards, every screen state, desktop and phone, the three disagreements resolved
- [B-02](docs/backlog/B-02-settings-plugin-modules-shared-server-composeapp.md) `[x]` - scaffold: settings plugin, modules `shared` / `server` / `composeApp` / `e2e`, CI, `CLAUDE.md`, docs check
- [B-03](docs/backlog/B-03-schema-migrations-seed-generator-and-sample.md) `[x]` - server: schema migrations, seed generator and sample-data fixtures, probes, the image with a zavarnik cache
- [B-04](docs/backlog/B-04-theme-registry-haulheader-and-productcard-renderers.md) `[x]` - contract + client: theme (colour roles, three bundled fonts), registry, `HaulHeader` and `ProductCard` renderers

**Browse**

- [B-05](docs/backlog/B-05-catalog-use-cases-and-the-home.md) `[x]` - server: catalog use cases (home, facets, product, delivery estimate) and the Home / Catalog / Product trees
- [B-06](docs/backlog/B-06-home-catalog-product-pngs.md) `[x]` - design refs: `Home_*`, `Catalog_*`, `Product_*` PNGs
- [B-07](docs/backlog/B-07-renderers-for-the-home-and-catalog.md) `[x]` - client: renderers for the Home and Catalog components; Loading / Error shells
- [B-08](docs/backlog/B-08-renderers-for-the-product-components.md) `[x]` - client: renderers for the Product components (without the dialogs)
- [B-52](docs/backlog/B-52-bought-this-month-on-the-product-page.md) `[x]` - server: «bought this month» on the product page
- [B-59](docs/backlog/B-59-home-s-promo-banners-lead-somewhere.md) `[x]` - server: home's promo banners lead somewhere

**Search**

- [B-09](docs/backlog/B-09-search-suggest-recent-searches-suggest-latency.md) `[x]` - server: search, suggest, recent searches; suggest latency measured on the seed
- [B-10](docs/backlog/B-10-search-screen-and-searchsuggestpanel.md) `[x]` - design refs + client: Search screen and `SearchSuggestPanel`
- [B-32](docs/backlog/B-32-catch-all-answers-500-with-unavailable.md) `[x]` - server: the catch-all answers 500 with the `unavailable` code
- [B-33](docs/backlog/B-33-the-product-description-headline-is-never.md) `[x]` - server: the product description's headline is never sent
- [B-35](docs/backlog/B-35-the-app-loads-screens-and-navigates.md) `[x]` - client: the app loads screens from the server and navigates between them
- [B-36](docs/backlog/B-36-a-reloaded-or-shared-address-answers-404.md) `[x]` - server: a reloaded or shared storefront address answers 404
- [B-38](docs/backlog/B-38-re-render-the-search-references-with-grayscale.md) `[x]` - design refs: re-render the Search references with grayscale text

**Cart and sign-in**

- [B-11](docs/backlog/B-11-guests-cart-promo-codes-changed-lines.md) `[x]` - server: guests, cart, promo codes, changed lines, the Cart tree
- [B-12](docs/backlog/B-12-shildik-sign-in-in-the-browser.md) `[x]` - server + client: shildik sign-in in the browser, customer creation, cart merge, header states
- [B-13](docs/backlog/B-13-cart-renderers.md) `[x]` - design refs + client: Cart renderers
- [B-37](docs/backlog/B-37-actions-the-trees-draw-but-do-not-carry.md) `[x]` - server + client: actions the trees draw but do not carry
- [B-45](docs/backlog/B-45-a-product-s-listing-name.md) `[x]` - server: a product's listing name, as cards, cart and orders write it
- [B-46](docs/backlog/B-46-a-closed-sign-in-popup-settles.md) `[x]` - client: a closed sign-in popup settles the sign-in
- [B-47](docs/backlog/B-47-a-sign-in-that-fails-with-a-js-error.md) `[x]` - client: a sign-in that fails with a browser error ends as not gone through
- [B-48](docs/backlog/B-48-the-product-page-adds-to-cart-and-buys-now.md) `[x]` - server + client: the product page adds to cart and buys now
- [B-49](docs/backlog/B-49-the-last-drawn-controls-without-actions.md) `[x]` - server + client: the last drawn controls without actions
- [B-54](docs/backlog/B-54-the-filter-sheet-stays-open-while-filtering.md) `[x]` - client: the filter sheet stays open while filtering
- [B-57](docs/backlog/B-57-a-deal-s-price-is-what-the-cart-charges.md) `[x]` - server: a deal's price is what the cart charges
- [B-58](docs/backlog/B-58-campaigns-and-deals-end.md) `[x]` - server: campaigns and deals end
- [B-61](docs/backlog/B-61-the-sale-s-promo-code-moves-with-it.md) `[x]` - server: the sale's promo code moves with the sale

**Checkout and orders**

- [B-14](docs/backlog/B-14-checkout-tree-slots-with-capacity-pickup.md) `[x]` - server: checkout tree, slots with capacity, pickup points, quote, the address form
- [B-15](docs/backlog/B-15-checkout-renderers-and-the-address-form.md) `[x]` - design refs + client: Checkout renderers and the address form
- [B-16](docs/backlog/B-16-placement-with-an-idempotency-key-the.md) `[x]` - server: placement with an idempotency key; the petich saga — reserve, authorise, confirm, compensate; the payment simulator
- [B-17](docs/backlog/B-17-fulfilment-simulator-capture-per-shipment-pickup.md) `[x]` - server: fulfilment simulator, capture per shipment, pickup codes
- [B-18](docs/backlog/B-18-order-tree-and-renderers-reorder.md) `[x]` - server + client: Order tree and renderers, reorder
- [B-39](docs/backlog/B-39-placement-refuses-a-quote-checkout-holds.md) `[x]` - server: placement refuses a quote the checkout is holding
- [B-40](docs/backlog/B-40-saving-an-address-updates-it-in-place.md) `[x]` - server: saving the address being delivered to updates it in place
- [B-41](docs/backlog/B-41-sign-in-returns-to-where-it-was-asked.md) `[x]` - client: sign-in returns to where it was asked for
- [B-42](docs/backlog/B-42-a-refused-address-form-holds-pickup-orders.md) `[x]` - server: a refused address form does not hold a pickup or locker order
- [B-44](docs/backlog/B-44-a-guest-on-a-customer-page-is-sent-to-sign-in.md) `[x]` - client: a guest on a customer page is sent to sign-in

**Account**

- [B-19](docs/backlog/B-19-account-overview-and-orders-history.md) `[x]` - server + client: Account overview and orders history
- [B-20](docs/backlog/B-20-saved-list-save-for-later-price.md) `[x]` - server + client: Saved list, save for later, price drops
- [B-21](docs/backlog/B-21-returns-and-refunds.md) `[x]` - server + client: returns and refunds
- [B-50](docs/backlog/B-50-the-return-dialog-names-the-points-share.md) `[x]` - server + client: the return dialog names the points share of a refund
- [B-51](docs/backlog/B-51-dialog-commands-are-not-review-commands.md) `[x]` - client: dialog commands are not review commands
- [B-55](docs/backlog/B-55-the-order-page-names-the-card-refund.md) `[x]` - server: the order page names what the card gets back

**Reviews**

- [B-22](docs/backlog/B-22-reviews-and-questions-the-two-dialog.md) `[x]` - server + client: reviews and questions, the two dialog routes and forms
- [B-43](docs/backlog/B-43-helpful-votes-on-reviews.md) `[x]` - server + client: «Helpful» votes on reviews
- [B-60](docs/backlog/B-60-dialogs-write-the-listing-name.md) `[x]` - server + shared: dialogs write the listing name, one groupedCount

**Loyalty**

- [B-23](docs/backlog/B-23-haul-plus-trial-and-benefits-points.md) `[x]` - server + client: Haul Plus trial and benefits, points ledger, redemption at checkout, delivery savings
- [B-24](docs/backlog/B-24-haul-pay-4-payments-two-weeks.md) `[x]` - server + client: Haul Pay, 4 payments two weeks apart
- [B-25](docs/backlog/B-25-recommendations-from-views-in-the-home.md) `[x]` - server: recommendations from views in the Home tree
- [B-53](docs/backlog/B-53-plus-members-see-campaign-prices-early.md) `[x]` - server: Plus members see campaign prices early

**Ship**

- [B-26](docs/backlog/B-26-the-whole-path-over-http-against.md) `[x]` - e2e: the whole path over HTTP against the composed stack
- [B-27](docs/backlog/B-27-helm-chart-tracy-metrik-katcher-wiring.md) `[x]` - ops: Helm chart, tracy / metrik / katcher wiring, the public demo stand
- [B-28](docs/backlog/B-28-first-load-size-and-time-of.md) `[x]` - measure: first-load size and time of the wasm bundle
- [B-29](docs/backlog/B-29-live-order-tracking-through-kompot-realtime.md) `[x]` - live order tracking through kompot-realtime
- [B-30](docs/backlog/B-30-product-images-through-object-storage.md) `[x]` - product images through object storage
- [B-31](docs/backlog/B-31-a-traffic-generator-that-walks-the.md) `[x]` - synthetic shoppers: a traffic generator that walks the e2e path continuously on the stand
- [B-34](docs/backlog/B-34-the-stand-serves-the-bundle-uncompressed.md) `[x]` - ops: the stand serves the wasm bundle uncompressed
- [B-56](docs/backlog/B-56-placement-moves-the-order-page-live.md) `[x]` - server: placement moves the order page live
- [B-62](docs/backlog/B-62-the-page-keeps-its-tree.md) `[x]` - client: a filter or a sort redraws the results, not the page
- [B-63](docs/backlog/B-63-answers-replace-what-changed.md) `[x]` - server + client: a filter answers with the parts that changed
- [B-64](docs/backlog/B-64-drop-the-override-workaround.md) `[x]` - client: back after a filter draws the address's page with kompot's own reset
- [B-65](docs/backlog/B-65-every-id-once-per-page.md) `[x]` - server: every node id appears once on a page

**Review**

- [B-66](docs/backlog/B-66-sign-in-reachable-from-everywhere.md) `[x]` - client: sign-in and sign-out work from every page and every way in
- [B-67](docs/backlog/B-67-error-pages-header-is-dead.md) `[x]` - client: the header on loading, error and not-found pages leads somewhere
- [B-68](docs/backlog/B-68-first-filter-reloads-the-page.md) `[x]` - server + client: the first filter on a category does not reload the page
- [B-69](docs/backlog/B-69-price-facet-does-nothing.md) `[x]` - client + server: the price filter can be used
- [B-70](docs/backlog/B-70-deals-vanish-at-midnight.md) `[x]` - server: a running stand keeps its deals of the day
- [B-71](docs/backlog/B-71-product-page-dead-links.md) `[x]` - client + server: what looks pressable on the product page does something
- [B-72](docs/backlog/B-72-header-and-footer-dead-words.md) `[x]` - client + server: the header strip and the footer do not pretend to be links
- [B-73](docs/backlog/B-73-phone-cannot-reach-catalog-and-orders.md) `[x]` - client: on a phone every part of the store is reachable
- [B-74](docs/backlog/B-74-account-tiles-lead-nowhere.md) `[x]` - client + server: the account page's tiles and old orders open
- [B-75](docs/backlog/B-75-feedback-after-a-press.md) `[x]` - client: a press shows that it worked
- [B-76](docs/backlog/B-76-promo-apply-sends-nothing.md) `[x]` - client: «Apply» on the cart's promo code is applied
- [B-77](docs/backlog/B-77-pages-beyond-four-unreachable.md) `[x]` - client + server: every page of results can be reached
- [B-78](docs/backlog/B-78-placeholders-on-the-stand.md) `[x]` - server + client: the stand shows pictures, not placeholder labels
- [B-79](docs/backlog/B-79-checkout-step-indicator-and-links.md) `[x]` - client + server: checkout's step indicator and summary tell the truth
- [B-80](docs/backlog/B-80-blank-first-load.md) `[x]` - client: the first load shows something before the app starts
- [B-81](docs/backlog/B-81-card-plus-says-added.md) `[x]` - server + client: a card's «+» says the item was added
- [B-82](docs/backlog/B-82-tablet-widths.md) `[x]` - client: the store reads well between a phone and 1440
- [B-83](docs/backlog/B-83-typed-input-before-every-press.md) `[x]` - client: every press that reads a field sees what was typed
- [B-84](docs/backlog/B-84-screenshot-fixtures-leak-state.md) `[x]` - test: screenshot fixtures do not depend on their order
- [B-85](docs/backlog/B-85-canvas-behind-the-code.md) `[x]` - design: the code is the reference; parity compares only the artboards that still describe the store
- [B-86](docs/backlog/B-86-reviews-photos-and-histogram.md) `[x]` - client + server: review photos open and the histogram filters
- [B-87](docs/backlog/B-87-fallback-rows.md) `[x]` - server: what home and the empty cart show when no deal is live
- [B-88](docs/backlog/B-88-a-return-restocks.md) `[x]` - server: a returned unit goes back to stock
- [B-89](docs/backlog/B-89-traffic-exercises-compensation.md) `[x]` - e2e: the synthetic shoppers also walk a declined payment
- [B-90](docs/backlog/B-90-review-loop-leftovers.md) `[x]` - client + server: the small leftovers of the review loop

**QA**

- [B-100](docs/backlog/B-100-cart-controls-look-what-they-do.md) `[x]` - client + server: the cart's controls look what they do
- [B-101](docs/backlog/B-101-returns-and-reorder-say-their-rules.md) `[x]` - server + client: returns and reorder say what they did and what is left
- [B-102](docs/backlog/B-102-catalog-filters-say-what-is-applied.md) `[x]` - server: the catalog's filters show exactly what is applied
- [B-103](docs/backlog/B-103-search-panel-keeps-the-scope.md) `[x]` - server: the search panel keeps the query and the scope
- [B-104](docs/backlog/B-104-product-page-polish.md) `[x]` - client + server: the product page keeps what the shopper chose
- [B-105](docs/backlog/B-105-shell-header-knows-the-customer.md) `[x]` - client: a page opened directly knows who is signed in
- [B-106](docs/backlog/B-106-display-face-loses-characters.md) `[x]` - client: the display face draws every character it is given
- [B-107](docs/backlog/B-107-copy-that-promises-nothing.md) `[x]` - server: the store does not promise what it does not have
- [B-108](docs/backlog/B-108-pages-look-alike.md) `[x]` - client + server: the same thing looks the same on every page
- [B-109](docs/backlog/B-109-saga-steps-in-tracy.md) `[x]` - server: an order's saga is visible in tracy
- [B-110](docs/backlog/B-110-order-updates-log-noise.md) `[x]` - server: a client leaving the order page is not an error
- [B-111](docs/backlog/B-111-tests-seed-fast.md) `[x]` - test: a test database is seeded as fast as before B-99
- [B-112](docs/backlog/B-112-first-press-focuses-the-field.md) `[-]` - client: the first press on a text field focuses it
- [B-113](docs/backlog/B-113-goldens-show-what-the-code-draws.md) `[x]` - test: every golden shows what the code draws now
- [B-114](docs/backlog/B-114-qa-test-cases.md) `[x]` - docs: a QA test-case catalogue the stand is walked against
- [B-91](docs/backlog/B-91-order-line-price-is-a-line-total.md) `[x]` - server: an order line's price is a unit price, and a return refunds what was paid
- [B-92](docs/backlog/B-92-a-failed-command-says-so.md) `[x]` - client: a command that fails or is refused tells the shopper
- [B-93](docs/backlog/B-93-refresh-after-an-in-place-tab.md) `[x]` - client: a press after switching a product tab redraws the page
- [B-94](docs/backlog/B-94-errors-that-retry-cannot-fix.md) `[x]` - client + server: an error page says what happened and offers what helps
- [B-95](docs/backlog/B-95-same-address-presses-do-nothing.md) `[x]` - client: a press to the page already shown refreshes it
- [B-96](docs/backlog/B-96-home-rows-share-ids.md) `[x]` - server: home never draws one product twice
- [B-97](docs/backlog/B-97-checkout-state-is-the-servers.md) `[x]` - client + server: what checkout shows is what it will place
- [B-98](docs/backlog/B-98-delivery-dates-and-fees-agree.md) `[x]` - server: delivery dates, fees and the address agree across pages
- [B-99](docs/backlog/B-99-reviews-and-questions-tell-the-truth.md) `[x]` - server + client: reviews and questions behave as they say

**QA run**

- [B-115](docs/backlog/B-115-a-guest-keeps-the-cart-on-a-customers-page.md) `[x]` - fix: a guest who opens a customer's page by its address keeps the cart
- [B-116](docs/backlog/B-116-back-from-the-provider-says-the-sign-in-did-not-go-through.md) `[x]` - fix: back from the provider's page says the sign-in did not go through
- [B-117](docs/backlog/B-117-a-malformed-link-opens-the-store.md) `[x]` - fix: a page address with broken percent-encoding opens the store
- [B-118](docs/backlog/B-118-a-click-outside-applies-the-price-bound.md) `[x]` - fix: a click outside a price field applies the bound typed into it
- [B-119](docs/backlog/B-119-search-chips-and-title-say-what-is-shown.md) `[x]` - fix: a search's title, chips and picker say what the grid shows
- [B-120](docs/backlog/B-120-out-of-stock-promises-no-delivery.md) `[x]` - fix: a product with nothing in stock promises no delivery date
- [B-121](docs/backlog/B-121-small-presses-and-copy-from-the-v040-run.md) `[x]` - fix: the small presses and lines the v0.4.0 run noticed
- [B-122](docs/backlog/B-122-the-stand-reports-to-katcher.md) `[x]` - ops: the stand's server reports to katcher
- [B-123](docs/backlog/B-123-maya-s-plus-savings-follow-the-seeding-year.md) `[x]` - fix: Maya's carried Plus savings belong to the year the stand was seeded
- [B-124](docs/backlog/B-124-the-empty-search-field-offers-recent-searches.md) `[x]` - fix: pressing the empty search field offers a customer's recent searches
- [B-125](docs/backlog/B-125-a-stale-stepper-does-not-bring-a-line-back.md) `[x]` - fix: a stepper on a line removed elsewhere does not bring it back
- [B-126](docs/backlog/B-126-the-accessible-tree-follows-the-page.md) `[x]` - fix: the accessible tree follows the page after a popup, and every button has a name
- [B-127](docs/backlog/B-127-a-database-outage-shows-in-seconds.md) `[x]` - fix: a database outage reaches the shopper in seconds, not in a minute and a half
- [B-128](docs/backlog/B-128-no-request-leaves-the-store-s-origin.md) `[x]` - fix: the storefront loads nothing from another origin
- [B-129](docs/backlog/B-129-small-lines-from-the-customer-walk.md) `[x]` - fix: the small lines the v0.4.0 customer walk noticed
- [B-130](docs/backlog/B-130-a-lapsed-sign-in-asks-the-guest-header.md) `[x]` - fix: a lapsed sign-in draws the guest's header, not the customer's
- [B-131](docs/backlog/B-131-the-presses-b-126-did-not-name.md) `[x]` - fix: the presses and fields B-126 did not name
- [B-132](docs/backlog/B-132-search-leftovers-from-the-v050-run.md) `[x]` - fix: an empty scoped panel, an out-of-date search link and the reviews link's address
- [B-133](docs/backlog/B-133-small-lines-from-the-v050-run.md) `[x]` - fix: the small lines the v0.5.0 run noticed
- [B-134](docs/backlog/B-134-a-bound-typed-while-the-other-loads-is-kept.md) `[x]` - fix: a price bound typed while the other bound's load is on its way is kept
- [B-135](docs/backlog/B-135-the-search-field-s-loose-ends.md) `[x]` - fix: the search field's loose ends — one letter, Escape, the empty page's notice
- [B-136](docs/backlog/B-136-small-lines-from-the-v051-run.md) `[x]` - fix: the small lines the v0.5.1 run noticed
- [B-137](docs/backlog/B-137-the-store-writes-curly-apostrophes.md) `[x]` - fix: every sentence the store writes uses ’, not a straight apostrophe
- [B-138](docs/backlog/B-138-the-cold-sign-in-menu-asks-on-press.md) `[x]` - client: the cold sign-in page's menu and picker ask for the header when pressed
- [B-139](docs/backlog/B-139-the-saga-rides-out-a-short-outage.md) `[x]` - server: the order saga rides out a short database outage
- [B-140](docs/backlog/B-140-the-outage-tests-hold-on-a-busy-runner.md) `[x]` - test: the database outage tests hold on a busy runner
- [B-141](docs/backlog/B-141-the-wasm-yarn-lock-task-does-not-flake.md) `[x]` - ci: kotlinWasmStoreYarnLock does not fail on a missing build/wasm/yarn.lock
- [B-142](docs/backlog/B-142-the-desktop-search-chips-reach-every-scope.md) `[x]` - fix: a search's chips row reaches every scope on a desktop
- [B-143](docs/backlog/B-143-the-product-photo-does-not-move-on-arrival.md) `[x]` - fix: the product photo stands where its placeholder stood
- [B-144](docs/backlog/B-144-the-photo-viewer-keeps-the-keyboard.md) `[x]` - fix: the review photo viewer keeps the keyboard after a press on its arrows
- [B-145](docs/backlog/B-145-a-failed-tick-in-the-filter-sheet-says-so.md) `[x]` - fix: a facet ticked in the filter sheet that fails says so over the sheet
- [B-146](docs/backlog/B-146-a-trial-over-a-page-with-no-tree-asks-the-header.md) `[x]` - fix: a Plus trial started over a page with no tree redraws the header
- [B-147](docs/backlog/B-147-sign-in-presses-offline-say-so.md) `[x]` - fix: a guest's sign-in presses offline say the store could not be reached
- [B-148](docs/backlog/B-148-katcher-files-what-is-broken.md) `[x]` - ops: katcher and the error log get what is broken, not a client's malformed link or an outage per page
- [B-149](docs/backlog/B-149-pictures-everywhere-a-product-is-shown.md) `[x]` - fix: every product tile draws its picture, and the sample products their own
- [B-150](docs/backlog/B-150-the-display-face-is-there-at-the-first-frame.md) `[x]` - fix: the display face is there at the store's first frame
- [B-151](docs/backlog/B-151-selection-controls-say-their-state.md) `[x]` - fix: selection controls say their state, dialogs hide the page beneath, and the trial dialog closes on Escape
- [B-152](docs/backlog/B-152-small-lines-from-the-v060-run.md) `[x]` - fix: the small lines the v0.6.0 run noticed
- [B-153](docs/backlog/B-153-the-product-placeholder-at-1024.md) `[x]` - fix: the product page's placeholder at 1024 is the page's two columns

**Web habits**

- [B-154](docs/backlog/B-154-words-select-and-the-right-button-on-the-product-page.md) `[x]` - feat: the product page's words select, and the right button opens the store's menu
- [B-155](docs/backlog/B-155-words-select-and-the-right-button-everywhere.md) `[x]` - feat: words select and the right button opens the store's menu on every page
- [B-157](docs/backlog/B-157-controls-keep-the-hand-and-crumbs-their-presses.md) `[x]` - fix: controls keep the hand over their words, and crumbs under a title take their presses

**Motion**

- [B-158](docs/backlog/B-158-the-storefront-moves.md) `[x]` - feat: the storefront moves — reveals, hovers, presses, pops, a shimmer and rolling figures
- [B-168](docs/backlog/B-168-arrival-is-quick-and-plays-once.md) `[x]` - fix: the arrival is quick above the fold, does not replay on Back, and hover is for a mouse

**Showcase**

- [B-159](docs/backlog/B-159-the-orders-history-answers-in-time.md) `[x]` - fix: the orders' history answers in time, however many orders the customer has
- [B-160](docs/backlog/B-160-the-stand-says-it-is-a-kotlin-demo.md) `[x]` - feat: the stand says it is a demo built with Kotlin, and links to its source
- [B-161](docs/backlog/B-161-every-page-has-its-title-and-preview.md) `[x]` - feat: every page has its own title, a description and a link preview
- [B-162](docs/backlog/B-162-a-visitor-tries-the-money-half-in-one-click.md) `[x]` - feat: a visitor tries checkout, the live order and a return as a demo shopper, in one click
- [B-163](docs/backlog/B-163-under-the-hood-shows-the-tree.md) `[x]` - feat: «Under the hood» shows the screen's kompot tree, what it cost and what updated
- [B-164](docs/backlog/B-164-a-public-feed-of-live-orders.md) `[x]` - feat: a public feed of live orders shows the saga's steps and its compensations
- [B-165](docs/backlog/B-165-readme-says-what-to-look-at.md) `[x]` - docs: the README says what to look at in five minutes, and the repository points at the stand
- [B-166](docs/backlog/B-166-sellers-and-brands-are-invented.md) `[x]` - fix: sellers and brands in the sample data are invented, not real companies'
- [B-167](docs/backlog/B-167-keyboard-focus-is-visible.md) `[x]` - fix: the control the keyboard is on is visibly marked
- [B-169](docs/backlog/B-169-on-a-phone-the-variant-comes-before-the-buy.md) `[x]` - fix: on a phone the product's variant is chosen before its buy buttons
- [B-170](docs/backlog/B-170-the-header-keeps-its-content-across-pages.md) `[x]` - fix: the header keeps its content while the next page loads
- [B-171](docs/backlog/B-171-search-finds-a-product-by-its-kind.md) `[x]` - fix: search finds a product by the words of its kind, not only of its name
- [B-172](docs/backlog/B-172-the-stores-promises-agree.md) `[x]` - fix: the store's promises agree with its rules and with each other
- [B-173](docs/backlog/B-173-the-stack-in-numbers.md) `[x]` - feat: «The stack in numbers» — start-up with and without the AOT cache, latency, memory, measured
- [B-174](docs/backlog/B-174-two-replicas.md) `[x]` - feat: the server runs as two replicas — an external bus, one leader for the simulators
- [B-175](docs/backlog/B-175-the-cost-of-compose-web.md) `[x]` - docs: audit the pixel workarounds since B-85 and write down what Compose for Web cost
- [B-176](docs/backlog/B-176-a-second-client-draws-the-same-trees.md) `[x]` - feat: a second client — desktop — draws the same server trees
- [B-177](docs/backlog/B-177-order-and-account-in-whole-pixels.md) `[x]` - refactor: lay the order and account pages out in whole pixels
- [B-178](docs/backlog/B-178-desktop-sign-in.md) `[x]` - feat: the desktop client signs in through the system browser
- [B-179](docs/backlog/B-179-a-blank-press-keeps-the-scroll.md) `[x]` - fix: a press on blank page space keeps the scroll where it is
- [B-180](docs/backlog/B-180-a-dark-theme.md) `[x]` - feat: a dark theme for the whole store
- [B-181](docs/backlog/B-181-vector-pictures.md) `[x]` - feat: pictures drawn as vectors, sharp at any size, with dark versions

**Mutation trial**

- [B-182](docs/backlog/B-182-class-names-that-differ-only-in-case.md) `[x]` - fix(server): no two classes whose names differ only in case
- [B-183](docs/backlog/B-183-the-outage-test-on-every-host.md) `[x]` - test(server): the outage test fails the database the same way on every host
- [B-184](docs/backlog/B-184-a-database-that-never-answers.md) `[x]` - fix(server): a database that never answers fails the start within seconds
- [B-185](docs/backlog/B-185-the-live-feed-bound-on-a-slow-host.md) `[x]` - test(server): the live feed's read bound counts from the moves' own span
- [B-186](docs/backlog/B-186-a-failed-test-stops-its-application.md) `[x]` - test(server): a test that fails stops the application it assembled
- [B-188](docs/backlog/B-188-closed-test-databases-are-dropped.md) `[x]` - test(server): a test database is dropped once its pool is closed
- [B-189](docs/backlog/B-189-a-terminated-connection-is-an-outage.md) `[x]` - fix(server): a connection the database terminated is answered 503
- [B-190](docs/backlog/B-190-mutation-testing-of-the-change.md) `[x]` - chore(server): mutation testing of the change an item makes
- [B-191](docs/backlog/B-191-every-terminated-state-is-tested.md) `[x]` - test(server): every state of a terminated connection is answered 503 under test

<!-- END INDEX -->

## Decisions worth not re-litigating

**A new item says what a developer will see or understand from it** (owner, 2026-11-01, after four reviews of
the stand). Haul is a showcase of the stack; 93 of the first 158 items were storefront polish, which a visitor
does not come for. An item that answers neither «what does a developer see» nor «what breaks the demo's path» is
not taken. The second client (B-176) is wanted, at low priority.

**The code is the reference; the canvas is a historical one** (owner, 2026-10-13, B-85; it replaces «a client
item is accepted against the canvas»). A client item is accepted by its goldens (`viddikVerify`) and its
scenarios. `viddikDesignParity` compares only the artboards that still describe the store
(`composeApp/src/desktopTest/snapshots/design/*.png`): a decided change that takes one past the tolerance moves
its PNG to `design/retired/` with the decision in `manifest.json`'s `retired` line, in the same pull request —
never a loosened threshold, never an edited or re-rendered reference. A number over the line with no decision
behind it is a defect.

**No feature, screen, endpoint or service documents** (2026-10-13, replacing «drafted in an open pull
request»). Their draft waited to land while about ninety items changed the code under it, and was closed
(youndie/haul#2). A decision goes into the research or the item that makes it, what the store must do into
the QA catalogue, and the code is the reference.
