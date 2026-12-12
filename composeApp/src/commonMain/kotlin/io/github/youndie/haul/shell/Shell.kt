package io.github.youndie.haul.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.youndie.haul.feature.cart.CART_LINES_TAG
import io.github.youndie.haul.feature.catalog.APPLIED_BOTTOM
import io.github.youndie.haul.feature.catalog.FILTERS_BOTTOM
import io.github.youndie.haul.feature.catalog.FILTERS_HEIGHT
import io.github.youndie.haul.feature.catalog.crumbsStyle
import io.github.youndie.haul.feature.catalog.crumbsTop
import io.github.youndie.haul.feature.catalog.kindsBottom
import io.github.youndie.haul.feature.catalog.kindsHeight
import io.github.youndie.haul.feature.catalog.titleBottom
import io.github.youndie.haul.feature.catalog.titleStyle
import io.github.youndie.haul.feature.catalog.titleTop
import io.github.youndie.haul.feature.checkout.CheckoutHeaderView
import io.github.youndie.haul.feature.identity.SignInActions
import io.github.youndie.haul.feature.product.BUY_BOX_WIDTH
import io.github.youndie.haul.feature.product.COLUMNS_GAP
import io.github.youndie.haul.feature.product.GALLERY_TAG
import io.github.youndie.haul.feature.product.detailsTop
import io.github.youndie.haul.feature.product.photoWeight
import io.github.youndie.haul.theme.HaulColors
import io.github.youndie.haul.theme.HaulType
import io.github.youndie.haul.theme.LocalHaulCompact
import io.github.youndie.haul.theme.LocalHaulMedium
import io.github.youndie.haul.ui.BalancedText
import io.github.youndie.haul.ui.CheckoutHeader
import io.github.youndie.haul.ui.HaulButton
import io.github.youndie.haul.ui.HaulHeader
import io.github.youndie.haul.ui.HaulHeaderView
import io.github.youndie.haul.ui.HaulIcons
import io.github.youndie.haul.ui.Icon
import io.github.youndie.haul.ui.Link
import io.github.youndie.haul.ui.LocalLogoAction
import io.github.youndie.haul.ui.Skeleton
import io.github.youndie.haul.ui.Text
import io.github.youndie.haul.ui.accented
import io.github.youndie.haul.ui.columnsIn
import io.github.youndie.haul.ui.gutter
import io.github.youndie.haul.ui.lineOf
import io.github.youndie.haul.ui.pressable
import io.github.youndie.kompot.standard.NavigateAction

// The client's own screens (research D2): what is drawn before a tree arrives and after a request for
// one fails. No server tree is involved, so the header is the client's — who is looking is not known
// yet — and the numbers are the artboards' (Home_Loading, Catalog_Loading, Home_Error, Catalog_Error).

/**
 * The header before any tree has arrived: the store's default place and promise, its top-level
 * categories, an account placeholder and no cart count. The server's header replaces it with the tree.
 *
 * It is a guest's (B-105: a customer's is [CUSTOMER_SHELL_HEADER]), and its controls lead where a guest's
 * header from the server would send them (B-67), by the addresses the
 * server's `Frame` fixes for every shopper: «Deals», the cart, «Orders» and «Saved» (a guest's — the
 * sign-in, returning to them, which sends a customer straight on), the account and «HAUL PLUS» (the
 * sign-in). Which address a category has is the server's to say, and no tree has said it yet: each word
 * of the category row, and each entry of «Catalog», opens the catalog's root ([CATALOG]), every
 * top-level category, one press from the one meant. Once the server has drawn a header for the shopper —
 * a tree's, or the header alone the shell asks for (B-105) — the shell draws that instead ([LocalShellHeader]).
 */
public val SHELL_HEADER: HaulHeader =
    run {
        val categories =
            listOf(
                "Electronics",
                "Home & Kitchen",
                "Fashion",
                "Beauty",
                "Kids & Toys",
                "Sports",
                "Grocery",
                "Auto",
                "Books",
                "Pets",
            )
        HaulHeader(
            id = "shell-header",
            deliverTo = "Brooklyn, NY 11211",
            deliveryPromise = "Free delivery over $35",
            customerName = null,
            cartCount = 0,
            searchPlaceholder = "Search products",
            categories = categories,
            account = NavigateAction(SignInActions.SIGN_IN),
            catalog = categories.map { Link(it, NavigateAction(CATALOG)) },
            deals = NavigateAction(DEALS),
            cart = NavigateAction(CART),
            orders = NavigateAction(SignInActions.returningTo(ORDERS)),
            saved = NavigateAction(SignInActions.returningTo(SAVED)),
            plus = NavigateAction(SignInActions.SIGN_IN),
        )
    }

/**
 * [SHELL_HEADER] for a customer (B-105): the shopper is signed in, and no answer of the server's has drawn the
 * header for her yet — a page she landed on with no tree, before the header alone ([ShellHeaders]) answers, or
 * when it does not. Her name and her cart are the server's to say, so the account slot reads «Account» and
 * opens the account's menu — the account and «Sign out» — and the cart has no count. «Orders» and «Saved» lead
 * straight to them, «HAUL PLUS» to the account, where the membership is drawn; the category words are
 * [SHELL_HEADER]'s, the catalog's root.
 */
public val CUSTOMER_SHELL_HEADER: HaulHeader =
    SHELL_HEADER.copy(
        customerName = ACCOUNT_LABEL,
        account = NavigateAction(ACCOUNT),
        orders = NavigateAction(ORDERS),
        saved = NavigateAction(SAVED),
        plus = NavigateAction(ACCOUNT),
    )

/** What a customer's account slot reads while her name is not known ([CUSTOMER_SHELL_HEADER]). */
public const val ACCOUNT_LABEL: String = "Account"

// The server's addresses (`Frame` on the server) the shell's own header follows before a tree names them.
private const val CATALOG = "/c"
private const val DEALS = "/deals"
internal const val CART: String = "/cart"
private const val ACCOUNT = "/account"
private const val ORDERS = "/account/orders"
private const val SAVED = "/account/saved"

/**
 * The header the shell draws over a page it draws itself — a placeholder, an error, a page that is not
 * there, the sign-in's (B-67): the last header the server drew for who is looking — a tree's, whose links
 * are the server's, or the header alone the shell asked for (B-105) — or, before any, [SHELL_HEADER] for a
 * guest and [CUSTOMER_SHELL_HEADER] for a customer ([ShellHeaders]). Outside the storefront — a screenshot —
 * it is [SHELL_HEADER].
 */
public val LocalShellHeader: ProvidableCompositionLocal<HaulHeader> = staticCompositionLocalOf { SHELL_HEADER }

/**
 * Whether [LocalShellHeader] is one the server drew for who is looking (B-170) — a tree's, an `update` of it, or
 * the header alone — rather than the client's own ([SHELL_HEADER], [CUSTOMER_SHELL_HEADER]). Outside the storefront
 * — a screenshot — it is not.
 */
public val LocalShellHeaderDrawn: ProvidableCompositionLocal<Boolean> = staticCompositionLocalOf { false }

/**
 * [LocalShellHeader] as a page still loading or failed draws it, the search field holding [query], a search's. Once
 * the server has drawn a header for who is looking ([LocalShellHeaderDrawn]) it is that header as it was drawn — the
 * shopper's name or «Sign in», the cart's count — and a page on its way changes nothing in it (B-170): the header
 * went back to its placeholders on every page visited. Before that — the first page on its way, or a page that came
 * with no tree and whose header alone did not arrive — who is looking is not known: the account slot is a
 * placeholder and the cart has no count.
 */
@Composable
internal fun PendingHeader(query: String? = null) {
    HaulHeaderView(LocalShellHeader.current.copy(query = query), pending = !LocalShellHeaderDrawn.current)
}

/** Why a screen's tree did not arrive, as the shell words it. */
public enum class ShellFailure(
    public val message: String,
) {
    /** The request never got an answer: no network, or the server is not there. */
    Unreachable("We couldn’t reach Haul. Check your connection and try again."),

    /** The server answered with an error of its own. */
    Server("Something went wrong on our side. Try again in a moment."),
    ;

    /**
     * A page's own reassurance — «Your query is still in the field.» — and what to do: the artboard's «Try again
     * in a moment» after an error of the server's, the connection to check when there was no answer (B-94).
     */
    internal fun with(reassurance: String): String =
        when (this) {
            Unreachable -> "We couldn’t reach Haul. $reassurance Check your connection and try again."
            Server -> "$reassurance Try again in a moment."
        }

    internal companion object {
        /** The failure [cause] is: no answer at all, or anything the server answered. */
        fun of(cause: Throwable): ShellFailure = if (cause is ScreenFailed.Unreachable) Unreachable else Server
    }
}

/**
 * The page a failed screen leaves: «[subject] didn’t *load*», why, and Retry. A search's
 * ([SearchError]) keeps the query in the header's field and says «Search didn’t *respond*».
 */
@Composable
public fun ErrorShell(
    subject: String,
    failure: ShellFailure,
    onRetry: () -> Unit = {},
) {
    ErrorPage({
        PendingHeader()
    }, accented("$subject didn’t\u00A0load", "load"), failure.message, balanced = false, onRetry)
}

/**
 * A failed search (Search_Error): the query stays in the field, and the shopper is told so — and whether the
 * server could not be reached or answered with an error of its own ([failure]).
 */
@Composable
public fun SearchError(
    query: String,
    failure: ShellFailure = ShellFailure.Server,
    onRetry: () -> Unit = {},
) {
    ErrorPage(
        { PendingHeader(query) },
        accented("Search didn’t respond", "respond"),
        failure.with("Your query is still in the field."),
        // `text-wrap: balance` keeps «didn’t respond» together at 1440 and breaks it on a phone,
        // where the two words do not fit one line.
        balanced = true,
        onRetry = onRetry,
    )
}

/**
 * A search for fewer characters than the server matches (`400 query_too_short`, B-94): said as it is, under
 * [header] with the query still in its field, and no Retry — the same query gets the same answer.
 *
 * With no query at all — `/search` bare, where «Open the page» on an out-of-date search link leads (B-132) — there
 * is nothing in the field to keep: the page asks for a search instead of saying the query is still there.
 */
@Composable
public fun SearchTooShort(
    query: String,
    header: HaulHeader = LocalShellHeader.current,
) {
    val typed = query.isNotBlank()
    NotFoundShell(
        header = header.copy(query = query),
        eyebrow = "Search",
        title = if (typed) "Keep typing" else "Start typing",
        accent = "typing",
        text =
            if (typed) {
                "Search needs at least two characters. Your query is still in the field: add to it and press Enter."
            } else {
                SEARCH_NOTHING_TYPED
            },
        actionLabel = null,
    )
}

/**
 * What the search page says with no query in its address (B-132): what to do, under «Start typing». Nothing was typed
 * to be too short, so it does not say the minimum as well (B-135).
 */
internal const val SEARCH_NOTHING_TYPED: String = "Type what you are looking for in the field and press Enter."

/**
 * An old or edited link the server refuses (`400`) for a reason no parameter of it names (B-94): under
 * [header], said to be out of date, with the page at its path — [onOpenPath], when the link has a query — or
 * home ([onHome]) as the way on. A parameter the server names is dropped without a page ([Recovery.Redirect]).
 */
@Composable
internal fun StaleLink(
    address: Address,
    header: HaulHeader,
    onOpenPath: () -> Unit,
    onHome: () -> Unit,
) {
    val hasQuery = '?' in address.value
    NotFoundShell(
        header = header,
        eyebrow = "link",
        title = "This link is out of date",
        accent = "out of date",
        text = "Part of its address is no longer valid: the page may have changed since the link was made.",
        actionLabel = if (hasQuery) "Open the page" else "Go to the home page",
        onAction = if (hasQuery) onOpenPath else onHome,
    )
}

@Composable
private fun ErrorPage(
    header: @Composable () -> Unit,
    title: AnnotatedString,
    message: String,
    balanced: Boolean,
    onRetry: () -> Unit,
) {
    val compact = LocalHaulCompact.current
    Column(Modifier.fillMaxWidth()) {
        header()
        Column(
            Modifier.padding(
                start = gutter(),
                end = gutter(),
                top = if (compact) 56.dp else 120.dp,
                bottom = if (compact) 96.dp else 200.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(if (compact) 20.dp else 28.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(HaulIcons.alert, 18.dp, HaulColors.error)
                Text("Something went wrong".uppercase(), HaulType.label(11f, 600, 0.08f).copy(color = HaulColors.error))
            }
            val style =
                HaulType
                    .display(
                        if (compact) 56f else 112f,
                        800,
                        letterSpacing = if (compact) -0.01f else -0.03f,
                        lineHeight = 0.9f,
                    ).copy(lineBreak = LineBreak.Simple)
            if (balanced) {
                BalancedText(title, style, Modifier.widthIn(max = 1000.dp))
            } else {
                // The canvas balances the title (`text-wrap: balance`), which keeps «didn’t load» together
                // at both widths; a no-break space keeps it together in a plain greedy break.
                Text(title, Modifier.widthIn(max = 1000.dp), style = style)
            }
            Text(
                message,
                HaulType
                    .text(
                        if (compact) 16f else 18f,
                        lineHeight = 1.5f,
                    ).copy(color = HaulColors.onSurfaceVariant),
                Modifier.widthIn(max = 560.dp),
            )
            HaulButton(
                "Retry",
                height = if (compact) 56.dp else 64.dp,
                radius = 18.dp,
                fill = HaulColors.primary,
                content = HaulColors.onPrimary,
                icon = HaulIcons.retry,
                iconFirst = true,
                onClick = onRetry,
            )
        }
    }
}

/** The home page before its tree: the campaign blocks, the category tiles and two product rows as placeholders. */
@Composable
public fun HomeLoading() {
    val compact = LocalHaulCompact.current
    val gutter = gutter()
    Column(Modifier.fillMaxWidth()) {
        PendingHeader()
        if (compact) {
            Column(
                Modifier.padding(start = gutter, end = gutter, top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Skeleton(Modifier.fillMaxWidth().height(440.dp), 24.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(2) { Skeleton(Modifier.weight(1f).height(200.dp), 24.dp) }
                }
            }
        } else {
            Row(
                Modifier.padding(start = gutter, end = gutter, top = 28.dp).height(560.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Skeleton(Modifier.weight(2f).fillMaxHeight(), 28.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    repeat(2) { Skeleton(Modifier.fillMaxWidth().weight(1f), 28.dp) }
                }
            }
        }
        LoadingSection(if (compact) 220.dp else 460.dp) {
            Grid(
                columns = if (compact) 4 else 8,
                count = 8,
                columnGap = if (compact) 10.dp else 16.dp,
                rowGap = 16.dp,
            ) {
                Column(it, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Skeleton(Modifier.fillMaxWidth().aspectRatio(1f), if (compact) 16.dp else 22.dp)
                    Skeleton(Modifier.fillMaxWidth(0.7f).height(14.dp), 5.dp)
                }
            }
        }
        LoadingSection(if (compact) 240.dp else 520.dp) { ProductRow() }
        LoadingSection(if (compact) 200.dp else 420.dp) { ProductRow() }
        Spacer(Modifier.height(if (compact) 64.dp else 80.dp))
    }
}

@Composable
private fun LoadingSection(
    title: Dp,
    content: @Composable () -> Unit,
) {
    val compact = LocalHaulCompact.current
    Column(Modifier.fillMaxWidth().padding(top = if (compact) 48.dp else 72.dp)) {
        Skeleton(
            Modifier
                .padding(start = gutter(), bottom = if (compact) 18.dp else 28.dp)
                .size(title, if (compact) 34.dp else 56.dp),
            10.dp,
        )
        content()
    }
}

/**
 * Six product placeholders: a row of six at 1440, as many as fit below it (four and two at 1024), a row of 160-wide
 * ones running off the edge on a phone.
 */
@Composable
private fun ProductRow() {
    if (LocalHaulCompact.current) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = gutter()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            repeat(6) { CardSkeleton(Modifier.width(160.dp)) }
        }
    } else {
        Box(Modifier.padding(horizontal = gutter())) {
            CardGrid(columns = 6, count = 6, columnGap = 24.dp, rowGap = 40.dp)
        }
    }
}

/**
 * Card placeholders [columns] across, or — on a desktop narrower than they hold — as many as the page's own grid
 * draws there ([columnsIn], B-82): at 1024 the category's twelve were four across beside the facets and its cards
 * three, so the page jumped once its tree arrived (B-136).
 */
@Composable
private fun CardGrid(
    columns: Int,
    count: Int,
    columnGap: Dp,
    rowGap: Dp,
) {
    val compact = LocalHaulCompact.current
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fitted = if (compact) columns else columnsIn(maxWidth, columnGap, columns)
        Grid(columns = fitted, count = count, columnGap = columnGap, rowGap = rowGap) { CardSkeleton(it) }
    }
}

/** The tag on a card's placeholder, for the test that measures them. */
internal const val CARD_SKELETON_TAG: String = "card-skeleton"

@Composable
private fun CardSkeleton(modifier: Modifier) {
    Column(modifier.testTag(CARD_SKELETON_TAG), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Skeleton(Modifier.fillMaxWidth().aspectRatio(1f), 18.dp)
        Skeleton(Modifier.fillMaxWidth(0.45f).height(22.dp), 6.dp)
        Skeleton(Modifier.fillMaxWidth().height(14.dp), 5.dp)
        Skeleton(Modifier.fillMaxWidth(0.7f).height(14.dp), 5.dp)
        Skeleton(Modifier.fillMaxWidth(0.35f).height(12.dp), 5.dp)
    }
}

@Composable
private fun Grid(
    columns: Int,
    count: Int,
    columnGap: Dp,
    rowGap: Dp,
    modifier: Modifier = Modifier,
    cell: @Composable (Modifier) -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(rowGap)) {
        (0 until count).chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(columnGap)) {
                row.forEach { _ -> cell(Modifier.weight(1f)) }
                repeat(columns - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

/**
 * A [width] × [bar] placeholder on a row as tall as a line of [style], the text the page draws there: what stands under
 * it is where the page puts it, and nothing moves when the page arrives (B-143).
 */
@Composable
private fun LineSkeleton(
    width: Dp,
    bar: Dp,
    radius: Dp,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    Box(modifier.height(lineOf(style)), contentAlignment = Alignment.CenterStart) {
        Skeleton(Modifier.size(width, bar), radius)
    }
}

/** A category page before its tree: crumbs, title, kinds, the facet column, the chips and twelve cards as placeholders. */
@Composable
public fun CatalogLoading() {
    val compact = LocalHaulCompact.current
    val gutter = gutter()
    Column(Modifier.fillMaxWidth()) {
        PendingHeader()
        Column(
            Modifier.padding(
                start = gutter,
                end = gutter,
                top = crumbsTop(compact),
                bottom = if (compact) 64.dp else 80.dp,
            ),
        ) {
            // Each row above the cards is as tall as the page's (B-143): the crumbs, the title, the kinds, the
            // filters — the cards stand where the page's arrive.
            LineSkeleton(if (compact) 240.dp else 320.dp, 12.dp, 5.dp, crumbsStyle())
            LineSkeleton(
                if (compact) 260.dp else 620.dp,
                if (compact) 50.dp else 96.dp,
                12.dp,
                titleStyle(compact),
                Modifier.padding(top = titleTop(compact), bottom = titleBottom(compact)),
            )
            Row(
                Modifier
                    .padding(bottom = kindsBottom(compact))
                    .fillMaxWidth()
                    .clipToBounds()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val pill = kindsHeight(compact)
                KIND_WIDTHS.forEach { Skeleton(Modifier.width(it.dp).height(pill), 22.dp) }
            }
            if (compact) {
                Row(
                    // Under «Filters» and the sort the page has the applied filters' row, there with none applied.
                    Modifier
                        .padding(bottom = FILTERS_BOTTOM + APPLIED_BOTTOM)
                        .wrapContentWidth(Alignment.Start, unbounded = true),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Two halves and a gap: the canvas lets the second run 10 px into the gutter.
                    repeat(2) { Skeleton(Modifier.width(179.dp).height(FILTERS_HEIGHT), 12.dp) }
                }
                Grid(columns = 2, count = 12, columnGap = 12.dp, rowGap = 28.dp) { CardSkeleton(it) }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                    FacetSkeleton()
                    Column(Modifier.weight(1f)) {
                        Row(
                            Modifier.fillMaxWidth().padding(bottom = 28.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            listOf(80, 80, 110, 150).forEach { Skeleton(Modifier.size(it.dp, 38.dp), 19.dp) }
                            Spacer(Modifier.weight(1f))
                            Skeleton(Modifier.size(150.dp, 44.dp), 12.dp)
                        }
                        CardGrid(columns = 4, count = 12, columnGap = 24.dp, rowGap = 40.dp)
                    }
                }
            }
        }
    }
}

/**
 * The crumbs and the title every listing opens with, as placeholders: the catalog's root (`/c`) and the deals
 * (`/deals`) draw them before their own blocks (B-108). [crumbs] is whether the page has a trail.
 */
@Composable
private fun TitleSkeleton(crumbs: Boolean) {
    val compact = LocalHaulCompact.current
    if (crumbs) Skeleton(Modifier.size(if (compact) 140.dp else 180.dp, 12.dp), 5.dp)
    Skeleton(
        Modifier
            .padding(top = if (crumbs) (if (compact) 16.dp else 20.dp) else 0.dp)
            .size(if (compact) 220.dp else 420.dp, if (compact) 50.dp else 96.dp),
        12.dp,
    )
}

/** The tags on the catalog's root's and the deals' placeholders, for the tests that tell them from the header alone. */
public const val CATEGORIES_LOADING_TAG: String = "categories-loading"
public const val DEALS_LOADING_TAG: String = "deals-loading"

/**
 * The catalog's root before its tree (B-108): the crumbs, «All categories» and the tiles of every top-level
 * category, eight to a row at 1440 and four on a phone, as home's tiles are drawn. No artboard draws the page.
 */
@Composable
public fun CategoriesLoading() {
    val compact = LocalHaulCompact.current
    val gutter = gutter()
    Column(Modifier.fillMaxWidth().testTag(CATEGORIES_LOADING_TAG)) {
        PendingHeader()
        Column(
            Modifier.padding(
                start = gutter,
                end = gutter,
                top = if (compact) 20.dp else 28.dp,
                bottom = if (compact) 64.dp else 80.dp,
            ),
        ) {
            TitleSkeleton(crumbs = true)
            Grid(
                columns = if (compact) 4 else 8,
                count = 16,
                columnGap = if (compact) 10.dp else 16.dp,
                rowGap = 16.dp,
                modifier = Modifier.padding(top = if (compact) 28.dp else 40.dp),
            ) {
                Column(it, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Skeleton(Modifier.fillMaxWidth().aspectRatio(1f), if (compact) 16.dp else 22.dp)
                    Skeleton(Modifier.fillMaxWidth(0.7f).height(14.dp), 5.dp)
                }
            }
        }
    }
}

/**
 * The deals before their tree (B-108): «Deals» and its count, «Deals of the day» over a row of cards — six at
 * 1440, a row running off the edge on a phone, as home draws the row — then «On sale» over a grid of cards.
 * No artboard draws the page.
 */
@Composable
public fun DealsLoading() {
    val compact = LocalHaulCompact.current
    val gutter = gutter()
    Column(Modifier.fillMaxWidth().testTag(DEALS_LOADING_TAG)) {
        PendingHeader()
        Column(Modifier.padding(start = gutter, end = gutter, top = if (compact) 20.dp else 28.dp)) {
            TitleSkeleton(crumbs = false)
            Skeleton(Modifier.padding(top = 12.dp).size(if (compact) 120.dp else 160.dp, 14.dp), 5.dp)
        }
        LoadingSection(if (compact) 220.dp else 420.dp) { ProductRow() }
        LoadingSection(if (compact) 140.dp else 240.dp) {
            Box(Modifier.padding(horizontal = gutter)) {
                CardGrid(
                    columns = if (compact) 2 else 4,
                    count = 8,
                    columnGap = if (compact) 12.dp else 24.dp,
                    rowGap = if (compact) 28.dp else 40.dp,
                )
            }
        }
        Spacer(Modifier.height(if (compact) 64.dp else 80.dp))
    }
}

private val KIND_WIDTHS = listOf(60, 96, 80, 120, 84, 72, 64)

/** The facet column's placeholder: a title bar and value bars per block, hairlines between. */
@Composable
private fun FacetSkeleton() {
    Column(Modifier.width(280.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FACET_BLOCKS.forEachIndexed { index, (title, rows) ->
            if (index >
                0
            ) {
                Box(
                    Modifier
                        .padding(
                            vertical = 12.dp,
                        ).fillMaxWidth()
                        .height(1.dp)
                        .background(HaulColors.outlineVariant),
                )
            }
            Skeleton(Modifier.size(title.dp, 16.dp), 6.dp)
            rows.forEach { Skeleton(Modifier.size(it.dp, 18.dp), 6.dp) }
        }
    }
}

private val FACET_BLOCKS =
    listOf(
        60 to listOf(280),
        70 to listOf(240, 240, 240, 240),
        80 to listOf(240, 240),
        70 to listOf(200, 200),
    )

/**
 * A page whose subject is not there (`404`): the client draws it with the header it already has — the
 * server's last for who is looking, or the client's own when the shopper landed on it (B-67, B-105:
 * [LocalShellHeader]) — an eyebrow, the title with its
 * accent, why, and the way on. The sign-in's
 * pages are drawn the same way (B-44, B-66): no [actionLabel] while there is nothing to press, and a
 * second way on, [secondaryLabel], as a link under the button.
 */
@Composable
public fun NotFoundShell(
    header: HaulHeader,
    eyebrow: String,
    title: String,
    accent: String,
    text: String,
    actionLabel: String?,
    onAction: () -> Unit = {},
    secondaryLabel: String? = null,
    onSecondary: () -> Unit = {},
) {
    val compact = LocalHaulCompact.current
    Column(Modifier.fillMaxWidth()) {
        HaulHeaderView(header)
        Column(
            Modifier.padding(
                start = gutter(),
                end = gutter(),
                top = if (compact) 56.dp else 120.dp,
                bottom = if (compact) 96.dp else 160.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(if (compact) 18.dp else 24.dp),
        ) {
            Text(eyebrow.uppercase(), HaulType.label(11f, 600, 0.08f).copy(color = HaulColors.outline))
            Text(
                accented(title, accent),
                Modifier.widthIn(max = 900.dp),
                style = notFoundTitle(compact),
            )
            Text(
                text,
                HaulType.text(if (compact) 16f else 18f, lineHeight = 1.5f).copy(color = HaulColors.onSurfaceVariant),
                Modifier.widthIn(max = 560.dp),
            )
            if (actionLabel != null) {
                HaulButton(
                    actionLabel,
                    height = if (compact) 56.dp else 64.dp,
                    radius = 18.dp,
                    fill = HaulColors.primary,
                    content = HaulColors.onPrimary,
                    icon = HaulIcons.arrowRight,
                    onClick = onAction,
                )
            }
            if (secondaryLabel != null) {
                Text(
                    secondaryLabel,
                    HaulType.text(if (compact) 15f else 16f, 600).copy(textDecoration = TextDecoration.Underline),
                    Modifier.pressable(onSecondary).padding(vertical = 6.dp),
                )
            }
        }
    }
}

/** The title of a [NotFoundShell]: the display face, set large. */
@Composable
internal fun notFoundTitle(compact: Boolean): TextStyle =
    HaulType
        .display(
            if (compact) 44f else 84f,
            800,
            letterSpacing = if (compact) -0.01f else -0.03f,
            lineHeight = 0.95f,
        ).copy(lineBreak = LineBreak.Simple)

/** A product page before its tree: crumbs, the photo, the identity and the buy box as placeholders, in the page's columns. */
@Composable
public fun ProductLoading() {
    val compact = LocalHaulCompact.current
    val gutter = gutter()
    Column(Modifier.fillMaxWidth()) {
        PendingHeader()
        Column(
            Modifier.padding(
                start = gutter,
                end = gutter,
                top = crumbsTop(compact),
                bottom = if (compact) 64.dp else 80.dp,
            ),
        ) {
            // The crumbs' row is the crumbs' line, not the bar's 12 px: the photo came 5 px lower (B-143).
            LineSkeleton(
                if (compact) 220.dp else 420.dp,
                12.dp,
                5.dp,
                crumbsStyle(),
                Modifier.padding(bottom = detailsTop(compact)),
            )
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                    Skeleton(Modifier.fillMaxWidth().aspectRatio(1f).testTag(GALLERY_TAG), 24.dp)
                    IdentitySkeleton(titleHeight = 34.dp)
                    BuyBoxSkeleton(Modifier.fillMaxWidth())
                }
            } else {
                // The page's columns from the page's own measures: three at 1440, two below 1280 with the buy box
                // under the title (B-82) — 1440's three there put a 262 px photo where a 444 px one arrives (B-153).
                val medium = LocalHaulMedium.current
                Row(horizontalArrangement = Arrangement.spacedBy(COLUMNS_GAP)) {
                    // The photo takes the gallery's width, as the page draws it since B-71 dropped the
                    // thumbnails: no column the page arrives without (B-104).
                    Skeleton(Modifier.weight(photoWeight(medium)).aspectRatio(1f).testTag(GALLERY_TAG), 28.dp)
                    Box(Modifier.weight(1f)) {
                        if (medium) {
                            IdentitySkeleton(titleHeight = 48.dp) { BuyBoxSkeleton(Modifier.fillMaxWidth()) }
                        } else {
                            IdentitySkeleton(titleHeight = 48.dp)
                        }
                    }
                    if (!medium) BuyBoxSkeleton(Modifier.width(BUY_BOX_WIDTH))
                }
            }
        }
    }
}

/** The brand, the title and the rating, then [buyBox] where the page puts it under them (below 1280), then the choices. */
@Composable
private fun IdentitySkeleton(
    titleHeight: Dp,
    buyBox: (@Composable () -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Skeleton(Modifier.size(60.dp, 13.dp), 5.dp)
        Skeleton(Modifier.fillMaxWidth().height(titleHeight), 10.dp)
        Skeleton(Modifier.fillMaxWidth(0.7f).height(titleHeight), 10.dp)
        Skeleton(Modifier.size(220.dp, 16.dp), 6.dp)
        Skeleton(Modifier.size(160.dp, 12.dp), 5.dp)
        buyBox?.invoke()
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(2) { Skeleton(Modifier.size(64.dp), 14.dp) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(150, 120, 120).forEach { Skeleton(Modifier.size(it.dp, 48.dp), 12.dp) }
        }
    }
}

@Composable
private fun BuyBoxSkeleton(modifier: Modifier) {
    Column(
        modifier
            .background(
                HaulColors.surfaceContainerLowest,
                androidx.compose.foundation.shape
                    .RoundedCornerShape(28.dp),
            ).padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Skeleton(Modifier.size(180.dp, 64.dp), 10.dp)
        Skeleton(Modifier.size(240.dp, 14.dp), 5.dp)
        Skeleton(Modifier.fillMaxWidth().height(64.dp), 18.dp)
        Skeleton(Modifier.fillMaxWidth().height(56.dp), 18.dp)
        Skeleton(Modifier.fillMaxWidth().height(14.dp), 5.dp)
        Skeleton(Modifier.fillMaxWidth(0.8f).height(14.dp), 5.dp)
        Skeleton(Modifier.fillMaxWidth().height(14.dp), 5.dp)
        Skeleton(Modifier.fillMaxWidth().height(80.dp), 18.dp)
    }
}

/**
 * A search before its tree (Search_Loading): the header already holds the query; a count, the title,
 * six category chips and ten cards as placeholders — five across at 1440, two on a phone.
 */
@Composable
public fun SearchLoading(query: String) {
    val compact = LocalHaulCompact.current
    val gutter = gutter()
    Column(Modifier.fillMaxWidth()) {
        PendingHeader(query)
        Column(
            Modifier.padding(
                start = gutter,
                end = gutter,
                top = if (compact) 24.dp else 36.dp,
                bottom = if (compact) 64.dp else 80.dp,
            ),
        ) {
            Skeleton(Modifier.size(140.dp, 13.dp), 5.dp)
            Skeleton(
                Modifier
                    .padding(top = 16.dp, bottom = if (compact) 20.dp else 26.dp)
                    .size(if (compact) 300.dp else 720.dp, if (compact) 50.dp else 96.dp),
                12.dp,
            )
            Row(
                Modifier
                    .padding(bottom = if (compact) 24.dp else 32.dp)
                    .fillMaxWidth()
                    .clipToBounds()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SEARCH_CHIP_WIDTHS.forEach {
                    Skeleton(
                        Modifier.width(it.dp).height(if (compact) 40.dp else 44.dp),
                        22.dp,
                    )
                }
            }
            if (compact) {
                Grid(columns = 2, count = 10, columnGap = 12.dp, rowGap = 28.dp) { CardSkeleton(it) }
            } else {
                CardGrid(columns = 5, count = 10, columnGap = 24.dp, rowGap = 40.dp)
            }
        }
    }
}

private val SEARCH_CHIP_WIDTHS = listOf(100, 140, 150, 130, 100, 90)

/** A failed cart (Cart_Error): nothing in it was lost, which is what the shopper is told, and why ([failure]). */
@Composable
public fun CartError(
    failure: ShellFailure = ShellFailure.Server,
    onRetry: () -> Unit = {},
) {
    ErrorPage(
        { PendingHeader() },
        accented("Your cart didn’t load", "load"),
        failure.with("Nothing in it was lost."),
        // `text-wrap: balance`: «Your cart / didn’t load» at both widths.
        balanced = true,
        onRetry = onRetry,
    )
}

/**
 * The cart before its tree (Cart_Loading): the title, two seller groups — one line, then two — and the
 * summary as placeholders; the summary beside the groups at 1440, under them on a phone.
 */
@Composable
public fun CartLoading() {
    val compact = LocalHaulCompact.current
    val gutter = gutter()
    Column(Modifier.fillMaxWidth()) {
        PendingHeader()
        Column(
            Modifier.padding(
                start = gutter,
                end = gutter,
                top = if (compact) 24.dp else 40.dp,
                bottom = if (compact) 64.dp else 96.dp,
            ),
        ) {
            // The title's row is the title's line (B-143): at 96 px the lines came 5 px lower.
            LineSkeleton(
                if (compact) 140.dp else 260.dp,
                if (compact) 50.dp else 96.dp,
                12.dp,
                titleStyle(compact),
                Modifier.padding(bottom = if (compact) 24.dp else 36.dp),
            )
            if (compact) {
                Column(Modifier.testTag(CART_LINES_TAG), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CartGroupSkeleton(lines = 1)
                    CartGroupSkeleton(lines = 2)
                    CartSummarySkeleton(Modifier.fillMaxWidth())
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    Column(
                        Modifier.weight(1f).testTag(CART_LINES_TAG),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        CartGroupSkeleton(lines = 1)
                        CartGroupSkeleton(lines = 2)
                    }
                    CartSummarySkeleton(Modifier.width(420.dp))
                }
            }
        }
    }
}

@Composable
private fun CartGroupSkeleton(lines: Int) {
    val compact = LocalHaulCompact.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(HaulColors.surfaceContainerLowest, RoundedCornerShape(24.dp))
            .padding(horizontal = if (compact) 16.dp else 28.dp, vertical = if (compact) 16.dp else 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Skeleton(Modifier.size(220.dp, 16.dp), 6.dp)
        repeat(lines) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(if (compact) 14.dp else 24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Skeleton(Modifier.size(22.dp), 6.dp)
                Skeleton(Modifier.size(if (compact) 88.dp else 128.dp), 16.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Skeleton(Modifier.fillMaxWidth(0.8f).height(16.dp), 6.dp)
                    Skeleton(Modifier.fillMaxWidth(0.5f).height(14.dp), 5.dp)
                }
                if (!compact) {
                    Skeleton(Modifier.size(112.dp, 48.dp), 14.dp)
                    Skeleton(Modifier.size(90.dp, 30.dp), 8.dp)
                }
            }
        }
    }
}

@Composable
private fun CartSummarySkeleton(modifier: Modifier) {
    Column(
        modifier
            .background(HaulColors.surfaceContainerLowest, RoundedCornerShape(28.dp))
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Skeleton(Modifier.size(220.dp, 30.dp), 8.dp)
        repeat(3) { Skeleton(Modifier.fillMaxWidth().height(14.dp), 5.dp) }
        Skeleton(Modifier.align(Alignment.End).size(160.dp, 52.dp), 10.dp)
        Skeleton(Modifier.fillMaxWidth().height(52.dp), 14.dp)
        Skeleton(Modifier.fillMaxWidth().height(64.dp), 18.dp)
    }
}

/**
 * The checkout's header before its tree (Checkout_Loading, Checkout_Error): the client's own copy of
 * what the server's tree draws, with no step marked — which one the shopper is on is the stored
 * checkout's, and only the tree knows it (B-79).
 */
public val CHECKOUT_SHELL_HEADER: CheckoutHeader =
    CheckoutHeader(
        id = "checkout-shell-header",
        steps = listOf("Delivery", "Payment", "Review"),
        current = -1,
        secureLabel = "Secure checkout",
    )

/**
 * A failed checkout (Checkout_Error): the cart is as it was, which is what the shopper is told, and why
 * ([failure]). A checkout with nothing to check out is the cart, not this page (B-94).
 */
@Composable
public fun CheckoutError(
    failure: ShellFailure = ShellFailure.Server,
    onRetry: () -> Unit = {},
) {
    ErrorPage(
        { CheckoutHeaderView(CHECKOUT_SHELL_HEADER, onHome = LocalLogoAction.current) },
        accented("Checkout didn’t load", "load"),
        failure.with("Your cart is unchanged."),
        // `text-wrap: balance`: «Checkout / didn’t load» at both widths.
        balanced = true,
        onRetry = onRetry,
    )
}

/**
 * The checkout before its tree (Checkout_Loading): the title, four sections and the order as
 * placeholders; the order beside the sections at 1440, under them on a phone.
 */
@Composable
public fun CheckoutLoading() {
    val compact = LocalHaulCompact.current
    val gutter = gutter()
    Column(Modifier.fillMaxWidth()) {
        CheckoutHeaderView(CHECKOUT_SHELL_HEADER, onHome = LocalLogoAction.current)
        Column(
            Modifier.padding(
                start = gutter,
                end = gutter,
                top = if (compact) 24.dp else 40.dp,
                bottom = if (compact) 64.dp else 96.dp,
            ),
        ) {
            Skeleton(
                Modifier
                    .padding(bottom = if (compact) 24.dp else 40.dp)
                    .size(if (compact) 240.dp else 520.dp, if (compact) 50.dp else 96.dp),
                12.dp,
            )
            val sections: @Composable (Modifier) -> Unit = { modifier ->
                Column(modifier, verticalArrangement = Arrangement.spacedBy(if (compact) 16.dp else 20.dp)) {
                    (if (compact) listOf(300, 330, 170, 280) else listOf(110, 220, 150, 110)).forEach {
                        CheckoutSectionSkeleton(it.dp)
                    }
                }
            }
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    sections(Modifier.fillMaxWidth())
                    CheckoutSummarySkeleton(Modifier.fillMaxWidth())
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    sections(Modifier.weight(1f))
                    CheckoutSummarySkeleton(Modifier.width(420.dp))
                }
            }
        }
    }
}

@Composable
private fun CheckoutSectionSkeleton(block: Dp) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(HaulColors.surfaceContainerLowest, RoundedCornerShape(24.dp))
            .padding(if (LocalHaulCompact.current) 20.dp else 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Skeleton(Modifier.size(240.dp, 30.dp), 8.dp)
        Skeleton(Modifier.fillMaxWidth().height(block), 18.dp)
    }
}

@Composable
private fun CheckoutSummarySkeleton(modifier: Modifier) {
    Column(
        modifier
            .background(HaulColors.surfaceContainerLowest, RoundedCornerShape(28.dp))
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Skeleton(Modifier.size(200.dp, 30.dp), 8.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { repeat(3) { Skeleton(Modifier.size(72.dp), 14.dp) } }
        repeat(3) { Skeleton(Modifier.fillMaxWidth().height(14.dp), 5.dp) }
        Skeleton(Modifier.align(Alignment.End).size(160.dp, 52.dp), 10.dp)
        Skeleton(Modifier.fillMaxWidth().height(64.dp), 18.dp)
    }
}

/**
 * An order's page before its tree (Order_Loading): the crumbs, the meta line and the title, the steps,
 * two shipments of two lines and the summary as placeholders; the summary beside the column at 1440,
 * under it on a phone.
 */
@Composable
public fun OrderLoading() {
    val compact = LocalHaulCompact.current
    val gutter = gutter()
    Column(Modifier.fillMaxWidth()) {
        PendingHeader()
        Column(
            Modifier.padding(
                start = gutter,
                end = gutter,
                top = if (compact) 24.dp else 40.dp,
                bottom = if (compact) 64.dp else 96.dp,
            ),
        ) {
            Skeleton(Modifier.size(260.dp, 12.dp), 5.dp)
            Skeleton(Modifier.padding(top = 20.dp).size(240.dp, 12.dp), 5.dp)
            Skeleton(
                Modifier
                    .padding(top = 16.dp, bottom = if (compact) 28.dp else 40.dp)
                    .size(if (compact) 300.dp else 760.dp, if (compact) 50.dp else 96.dp),
                12.dp,
            )
            val column: @Composable (Modifier) -> Unit = { modifier ->
                Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OrderStepsSkeleton()
                    repeat(2) { OrderShipmentSkeleton() }
                }
            }
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    column(Modifier.fillMaxWidth())
                    OrderSummarySkeleton(Modifier.fillMaxWidth())
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    column(Modifier.weight(1f))
                    OrderSummarySkeleton(Modifier.width(420.dp))
                }
            }
        }
    }
}

@Composable
private fun OrderStepsSkeleton() {
    val compact = LocalHaulCompact.current
    Row(
        Modifier
            .fillMaxWidth()
            .background(HaulColors.surfaceContainerLowest, RoundedCornerShape(24.dp))
            .padding(horizontal = if (compact) 20.dp else 32.dp, vertical = if (compact) 22.dp else 28.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(4) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Skeleton(Modifier.fillMaxWidth().height(8.dp), 4.dp)
                Skeleton(Modifier.fillMaxWidth(0.6f).height(12.dp), 5.dp)
            }
        }
    }
}

@Composable
private fun OrderShipmentSkeleton() {
    val compact = LocalHaulCompact.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(HaulColors.surfaceContainerLowest, RoundedCornerShape(24.dp))
            .padding(if (compact) 20.dp else 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Skeleton(Modifier.size(240.dp, 16.dp), 6.dp)
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Skeleton(Modifier.size(if (compact) 72.dp else 88.dp), 14.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Skeleton(Modifier.fillMaxWidth(0.8f).height(16.dp), 6.dp)
                    Skeleton(Modifier.fillMaxWidth(0.45f).height(14.dp), 5.dp)
                }
            }
        }
    }
}

@Composable
private fun OrderSummarySkeleton(modifier: Modifier) {
    Column(
        modifier
            .background(HaulColors.surfaceContainerLowest, RoundedCornerShape(28.dp))
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Skeleton(Modifier.size(180.dp, 30.dp), 8.dp)
        repeat(3) { Skeleton(Modifier.fillMaxWidth().height(14.dp), 5.dp) }
        Skeleton(Modifier.align(Alignment.End).size(140.dp, 44.dp), 10.dp)
        Skeleton(Modifier.fillMaxWidth().height(60.dp), 14.dp)
    }
}

/** A failed account (Account_Error): «Your account didn’t *load*», why ([failure]), and Retry. */
@Composable
public fun AccountError(
    failure: ShellFailure = ShellFailure.Server,
    onRetry: () -> Unit = {},
) {
    ErrorPage(
        { PendingHeader() },
        accented("Your account didn’t load", "load"),
        failure.message,
        // `text-wrap: balance`: «Your account / didn’t load» at both widths.
        balanced = true,
        onRetry = onRetry,
    )
}

/**
 * The account before its tree (Account_Loading) — the overview's and the orders' alike: the profile and
 * the menu (on a phone, the profile row and three tabs), the title, three tiles and two order cards as
 * placeholders.
 */
@Composable
public fun AccountLoading() {
    val compact = LocalHaulCompact.current
    AccountPageLoading { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(if (compact) 32.dp else 40.dp)) {
            Skeleton(Modifier.size(if (compact) 200.dp else 420.dp, if (compact) 50.dp else 96.dp), 12.dp)
            if (compact) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) { repeat(3) { AccountTileSkeleton(Modifier.fillMaxWidth()) } }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) { repeat(3) { AccountTileSkeleton(Modifier.weight(1f)) } }
            }
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Skeleton(Modifier.size(240.dp, 36.dp), 8.dp)
                repeat(2) { AccountOrderSkeleton() }
            }
        }
    }
}

/**
 * The Saved list before its tree (Saved_Loading, B-20): the account's profile and menu, the title, the two
 * chips and twelve cards as placeholders — four to a row at 1440, two on a phone.
 */
@Composable
public fun SavedLoading() {
    val compact = LocalHaulCompact.current
    AccountPageLoading { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(if (compact) 32.dp else 40.dp)) {
            Skeleton(Modifier.size(if (compact) 180.dp else 320.dp, if (compact) 50.dp else 96.dp), 12.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(90, 170).forEach { Skeleton(Modifier.size(it.dp, 44.dp), 22.dp) }
            }
            if (compact) {
                Grid(columns = 2, count = 12, columnGap = 12.dp, rowGap = 28.dp) { CardSkeleton(it) }
            } else {
                CardGrid(columns = 4, count = 12, columnGap = 24.dp, rowGap = 40.dp)
            }
        }
    }
}

/** A failed Saved list (Saved_Error): «Saved didn’t *load*», why ([failure]), and Retry. */
@Composable
public fun SavedError(
    failure: ShellFailure = ShellFailure.Server,
    onRetry: () -> Unit = {},
) {
    ErrorPage(
        { PendingHeader() },
        accented("Saved didn’t load", "load"),
        failure.message,
        // `text-wrap: balance`: one line at 1440, «Saved / didn’t load» on a phone.
        balanced = true,
        onRetry = onRetry,
    )
}

/**
 * An account page before its tree: the pending header, the profile and the menu — on a phone the profile
 * row and three tabs above the page — and the page's own placeholders, [main].
 */
@Composable
private fun AccountPageLoading(main: @Composable (Modifier) -> Unit) {
    val compact = LocalHaulCompact.current
    // The placeholders move with the layout instead of starting over when the window crosses the phone width.
    val placeholders = remember(main) { movableContentOf(main) }
    Column(Modifier.fillMaxWidth()) {
        PendingHeader()
        if (compact) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 64.dp)) {
                Column(Modifier.padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    AccountProfileSkeleton(avatar = 48.dp, name = 14.dp, subtitle = 100.dp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(100, 80, 80).forEach { Skeleton(Modifier.size(it.dp, 44.dp), 22.dp) }
                    }
                }
                placeholders(Modifier.fillMaxWidth())
            }
        } else {
            Row(Modifier.padding(start = 48.dp, end = 48.dp, top = 40.dp, bottom = 96.dp)) {
                Column(Modifier.width(280.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    AccountProfileSkeleton(avatar = 64.dp, name = 16.dp, subtitle = 110.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Skeleton(Modifier.fillMaxWidth().height(48.dp), 14.dp)
                        Skeleton(
                            Modifier.padding(horizontal = 16.dp, vertical = 14.dp).fillMaxWidth(0.7f).height(20.dp),
                            6.dp,
                        )
                        Skeleton(Modifier.padding(horizontal = 16.dp).fillMaxWidth(0.6f).height(20.dp), 6.dp)
                    }
                }
                Spacer(Modifier.width(48.dp))
                placeholders(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AccountProfileSkeleton(
    avatar: Dp,
    name: Dp,
    subtitle: Dp,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(if (avatar < 64.dp) 12.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Skeleton(Modifier.size(avatar), avatar / 2)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Skeleton(Modifier.size(140.dp, name), if (name > 14.dp) 6.dp else 5.dp)
            Skeleton(Modifier.size(subtitle, 12.dp), 5.dp)
        }
    }
}

@Composable
private fun AccountTileSkeleton(modifier: Modifier) {
    Column(
        modifier
            .background(HaulColors.surfaceContainerLowest, RoundedCornerShape(24.dp))
            .padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Skeleton(Modifier.size(80.dp, 11.dp), 4.dp)
        Skeleton(Modifier.size(140.dp, 52.dp), 10.dp)
        Skeleton(Modifier.fillMaxWidth(0.8f).height(14.dp), 5.dp)
    }
}

@Composable
private fun AccountOrderSkeleton() {
    Column(
        Modifier
            .fillMaxWidth()
            .background(HaulColors.surfaceContainerLowest, RoundedCornerShape(24.dp))
            .padding(horizontal = 32.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Skeleton(Modifier.size(260.dp, 12.dp), 5.dp)
        Skeleton(Modifier.fillMaxWidth(0.7f).height(32.dp), 8.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) { Skeleton(Modifier.weight(1f).height(8.dp), 4.dp) }
        }
    }
}
