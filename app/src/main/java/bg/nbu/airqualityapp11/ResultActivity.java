package bg.nbu.airqualityapp11;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class ResultActivity extends AppCompatActivity {

    public static String CITY_NAME;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        CITY_NAME = getIntent().getStringExtra("CITY_NAME");

        SummaryFragment summaryFragment = new SummaryFragment();
        Bundle bundle = new Bundle();
        bundle.putString("CITY", CITY_NAME);
        summaryFragment.setArguments(bundle);

        DetailsFragment detailsFragment = new DetailsFragment();
        detailsFragment.setArguments(bundle);

        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();

        transaction.replace(R.id.fragment_summary, summaryFragment);
        transaction.replace(R.id.fragment_details, detailsFragment);

        transaction.commit();
    }
}