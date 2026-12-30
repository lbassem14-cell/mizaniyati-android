package dz.mizaniyati.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import dz.mizaniyati.app.model.Expense
import dz.mizaniyati.app.model.ExpenseCategory
import dz.mizaniyati.app.model.ShoppingItem

class BudgetDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_EXPENSES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_AMOUNT REAL NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_DATE_ISO TEXT NOT NULL,
                $COL_NOTE TEXT NOT NULL DEFAULT '',
                $COL_CREATED_AT INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_SHOPPING (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_ESTIMATED REAL NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_IS_BOUGHT INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXPENSES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SHOPPING")
        onCreate(db)
    }

    fun insertExpense(expense: Expense): Long {
        val values = ContentValues().apply {
            put(COL_TITLE, expense.title)
            put(COL_AMOUNT, expense.amountDzd)
            put(COL_CATEGORY, expense.category.name)
            put(COL_DATE_ISO, expense.dateIso)
            put(COL_NOTE, expense.note)
            put(COL_CREATED_AT, expense.createdAtMillis)
        }
        return writableDatabase.insert(TABLE_EXPENSES, null, values)
    }

    fun deleteExpense(id: Long) {
        writableDatabase.delete(TABLE_EXPENSES, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun updateExpense(expense: Expense) {
        val values = ContentValues().apply {
            put(COL_TITLE, expense.title)
            put(COL_AMOUNT, expense.amountDzd)
            put(COL_CATEGORY, expense.category.name)
            put(COL_DATE_ISO, expense.dateIso)
            put(COL_NOTE, expense.note)
        }
        writableDatabase.update(
            TABLE_EXPENSES,
            values,
            "$COL_ID = ?",
            arrayOf(expense.id.toString())
        )
    }

    fun getAllExpenses(): List<Expense> {
        val list = mutableListOf<Expense>()
        val cursor = readableDatabase.query(
            TABLE_EXPENSES,
            null,
            null,
            null,
            null,
            null,
            "$COL_DATE_ISO DESC, $COL_CREATED_AT DESC"
        )
        cursor.use {
            val idIdx = it.getColumnIndexOrThrow(COL_ID)
            val titleIdx = it.getColumnIndexOrThrow(COL_TITLE)
            val amountIdx = it.getColumnIndexOrThrow(COL_AMOUNT)
            val catIdx = it.getColumnIndexOrThrow(COL_CATEGORY)
            val dateIdx = it.getColumnIndexOrThrow(COL_DATE_ISO)
            val noteIdx = it.getColumnIndexOrThrow(COL_NOTE)
            val createdIdx = it.getColumnIndexOrThrow(COL_CREATED_AT)
            while (it.moveToNext()) {
                list.add(
                    Expense(
                        id = it.getLong(idIdx),
                        title = it.getString(titleIdx),
                        amountDzd = it.getDouble(amountIdx),
                        category = ExpenseCategory.fromName(it.getString(catIdx)),
                        dateIso = it.getString(dateIdx),
                        note = it.getString(noteIdx),
                        createdAtMillis = it.getLong(createdIdx)
                    )
                )
            }
        }
        return list
    }

    fun insertShoppingItem(item: ShoppingItem): Long {
        val values = ContentValues().apply {
            put(COL_NAME, item.name)
            put(COL_ESTIMATED, item.estimatedDzd)
            put(COL_CATEGORY, item.category.name)
            put(COL_IS_BOUGHT, if (item.isBought) 1 else 0)
        }
        return writableDatabase.insert(TABLE_SHOPPING, null, values)
    }

    fun deleteShoppingItem(id: Long) {
        writableDatabase.delete(TABLE_SHOPPING, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun getAllShoppingItems(): List<ShoppingItem> {
        val list = mutableListOf<ShoppingItem>()
        val cursor = readableDatabase.query(
            TABLE_SHOPPING,
            null,
            null,
            null,
            null,
            null,
            "$COL_ID DESC"
        )
        cursor.use {
            val idIdx = it.getColumnIndexOrThrow(COL_ID)
            val nameIdx = it.getColumnIndexOrThrow(COL_NAME)
            val estIdx = it.getColumnIndexOrThrow(COL_ESTIMATED)
            val catIdx = it.getColumnIndexOrThrow(COL_CATEGORY)
            val boughtIdx = it.getColumnIndexOrThrow(COL_IS_BOUGHT)
            while (it.moveToNext()) {
                list.add(
                    ShoppingItem(
                        id = it.getLong(idIdx),
                        name = it.getString(nameIdx),
                        estimatedDzd = it.getDouble(estIdx),
                        category = ExpenseCategory.fromName(it.getString(catIdx)),
                        isBought = it.getInt(boughtIdx) == 1
                    )
                )
            }
        }
        return list
    }

    companion object {
        private const val DATABASE_NAME = "mizaniyati.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_EXPENSES = "expenses"
        private const val TABLE_SHOPPING = "shopping_items"

        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_AMOUNT = "amount_dzd"
        private const val COL_CATEGORY = "category"
        private const val COL_DATE_ISO = "date_iso"
        private const val COL_NOTE = "note"
        private const val COL_CREATED_AT = "created_at"

        private const val COL_NAME = "name"
        private const val COL_ESTIMATED = "estimated_dzd"
        private const val COL_IS_BOUGHT = "is_bought"
    }
}
