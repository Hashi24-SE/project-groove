package com.hapi.project_groove.util;

import android.content.Context;
import android.content.Intent;

public class IntentUtil {

    public static void startActivity(Context context,Class<?> theActivity){
        Intent intent = new Intent(context,theActivity);
        context.startActivity(intent);
    }
}
