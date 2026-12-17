package com.mindarc.routiq.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.mindarc.routiq.data.local.dao.AttendanceDao;
import com.mindarc.routiq.data.local.dao.BreakfastDao;
import com.mindarc.routiq.data.local.dao.LeaveDao;
import com.mindarc.routiq.data.local.entity.AttendanceEntity;
import com.mindarc.routiq.data.local.entity.BreakfastEntity;
import com.mindarc.routiq.data.local.entity.LeaveEntity;

@Database(
    entities = {
        AttendanceEntity.class,
        LeaveEntity.class,
        BreakfastEntity.class
    },
    version = 1,
    exportSchema = false
)
public abstract class RoutiqDatabase extends RoomDatabase {

    public abstract AttendanceDao attendanceDao();
    public abstract LeaveDao leaveDao();
    public abstract BreakfastDao breakfastDao();

    private static volatile RoutiqDatabase INSTANCE;

    public static RoutiqDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            synchronized (RoutiqDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        RoutiqDatabase.class,
                        "routiq_database"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
