package dev.jdbenitez94.criollo.kryptostore.crypto

import com.sun.jna.Pointer
import com.sun.jna.platform.win32.WinCrypt
import com.sun.jna.ptr.PointerByReference
import com.sun.jna.win32.StdCallLibrary

/** Narrow Crypt32 surface for production load + test seams. */
internal interface WindowsCrypt32Library : StdCallLibrary {
    @Suppress("FunctionNaming", "FunctionName") // Win32 stdcall export name must match Crypt32 exactly.
    fun CryptProtectData(
        pDataIn: WinCrypt.DATA_BLOB,
        szDataDescr: String?,
        pOptionalEntropy: WinCrypt.DATA_BLOB?,
        pvReserved: Pointer?,
        pPromptStruct: Pointer?,
        dwFlags: Int,
        pDataOut: WinCrypt.DATA_BLOB,
    ): Boolean

    @Suppress("FunctionNaming", "FunctionName") // Win32 stdcall export name must match Crypt32 exactly.
    fun CryptUnprotectData(
        pDataIn: WinCrypt.DATA_BLOB,
        ppszDataDescr: PointerByReference?,
        pOptionalEntropy: WinCrypt.DATA_BLOB?,
        pvReserved: Pointer?,
        pPromptStruct: Pointer?,
        dwFlags: Int,
        pDataOut: WinCrypt.DATA_BLOB,
    ): Boolean
}
