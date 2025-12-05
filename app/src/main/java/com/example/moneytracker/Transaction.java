package com.example.moneytracker;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "transactions")
public class Transaction implements Parcelable {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String type;
    public double amount;
    public String category;
    public String description;
    public String date;
    public String paymentMethod;
    public long createdAt;

    public Transaction() {}


    public Transaction(String type, double amount, String category, String description, String date, String paymentMethod) {
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
        this.paymentMethod = paymentMethod;
        this.createdAt = System.currentTimeMillis();
    }

    protected Transaction(Parcel in) {
        id = in.readInt();
        type = in.readString();
        amount = in.readDouble();
        category = in.readString();
        description = in.readString();
        date = in.readString();
        paymentMethod = in.readString();
        createdAt = in.readLong();
    }

    public static final Creator<Transaction> CREATOR = new Creator<Transaction>() {
        @Override
        public Transaction createFromParcel(Parcel in) {
            return new Transaction(in);
        }

        @Override
        public Transaction[] newArray(int size) {
            return new Transaction[size];
        }
    };

    public String getType() {
        return type;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(type);
        dest.writeDouble(amount);
        dest.writeString(category);
        dest.writeString(description);
        dest.writeString(date);
        dest.writeString(paymentMethod);
        dest.writeLong(createdAt);
    }
}
