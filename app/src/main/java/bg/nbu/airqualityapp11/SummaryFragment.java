package bg.nbu.airqualityapp11;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

public class SummaryFragment extends Fragment {

    private String cityName;

    public SummaryFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_summary, container, false);

        if (getArguments() != null) {
            cityName = getArguments().getString("CITY");
        }

        TextView textViewCity = view.findViewById(R.id.textCitySummary);
        textViewCity.setText("City: " + cityName);

        return view;
    }
}