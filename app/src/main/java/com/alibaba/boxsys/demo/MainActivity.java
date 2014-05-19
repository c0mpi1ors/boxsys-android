package com.alibaba.boxsys.demo;

import android.support.v7.app.ActionBarActivity;
import android.support.v7.app.ActionBar;
import android.support.v4.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.SimpleAdapter;

import com.alibaba.boxsys2.engine.BoxSys;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


public class MainActivity extends ActionBarActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BoxSys.initBoxSys(this.getApplication(), 100);

        if (savedInstanceState == null) {

            switchContent(null, new PlaceholderFragment());
        }
    }

    // call stack
    List<Fragment> callStack = new ArrayList<Fragment>();

    public void switchContent(Fragment from, Fragment to) {

        if (from != null)
            callStack.add(from);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, to)
                .commit();
    }

    @Override
    public void onBackPressed() {
//        super.onBackPressed();

        if (callStack.size()>0) {

            Fragment fragment = callStack.get(callStack.size()-1);
            callStack.remove(callStack.size()-1);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        } else  {
            super.onBackPressed(); // quit app
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * A placeholder fragment containing a simple view.
     */
    public static class PlaceholderFragment extends Fragment {

        public PlaceholderFragment() {
        }

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                Bundle savedInstanceState) {
            View rootView = inflater.inflate(R.layout.fragment_main, container, false);

            ListView list = (ListView) rootView.findViewById(R.id.listView);

            SimpleAdapter listItemAdapter = new SimpleAdapter(container.getContext(),
                    getData(),
                    R.layout.fragment_main_cell,
                    new String[] {"ItemImage","ItemTitle"},
                    new int[] {R.id.ItemImage,R.id.ItemTitle}
            );

            list.setAdapter(listItemAdapter);

            list.setOnItemClickListener(new AdapterView.OnItemClickListener() {

                @Override
                public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

                    if (i == 0) {
                        switchFragment(new BoxsysFragment());
                    }
                }
            });

            return rootView;
        }

        private List getData(){

            ArrayList<HashMap<String, Object>> listItem = new ArrayList<HashMap<String, Object>>();
            HashMap<String, Object> map = new HashMap<String, Object>();
            map.put("ItemImage", R.drawable.i1);
            map.put("ItemTitle", "Simple Boxsys Layout");
            listItem.add(map);

            return listItem;
        }

        private void switchFragment(Fragment fragment) {

            if (getActivity() == null){
                return;
            }

            if (getActivity() instanceof MainActivity) {

                MainActivity ma = (MainActivity) getActivity();
                ma.switchContent(this, fragment);
            }
        }
    }

}
