package com.upb.exploradormercado.util

import com.upb.exploradormercado.model.Moneda
import java.util.Locale

/** 1234.5 -> "$ 1,234.50" ; con BOB -> "Bs 1,234.50". */
fun Double.comoMoneda(moneda: Moneda): String =
    "${moneda.simbolo} ${String.format(Locale.US, "%,.2f", this)}"

/** 0.92013 -> "0.9201" (las tasas se muestran con 4 decimales). */
fun Double.comoTasa(): String = String.format(Locale.US, "%.4f", this)
