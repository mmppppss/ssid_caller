package com.mmppppss.bytes;


import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class MainActivity extends Activity {

    private GridView gridView;
    private Button btnAdd;
    private ArrayList<NumberModel> numberList;
    private NumberAdapter adapter;
    private DBHelper db;
    private static final Pattern USSD_PATTERN = Pattern.compile("^\\*[0-9*#]+#?$");
    private static final int REQUEST_CALL = 1;
    private String pendingUSSD = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DBHelper(this);
        gridView = findViewById(R.id.gridNumbers);
        btnAdd = findViewById(R.id.btnAdd);
        loadData();

        gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
				@Override public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
					//showDialConfirm(numberList.get(pos));
					makeCall(numberList.get(pos).getCode());
				}
			});
        gridView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
				@Override public boolean onItemLongClick(AdapterView<?> p, View v, int pos, long id) {
					showDeleteConfirm(numberList.get(pos));
					
					return true;
				}
			});
        btnAdd.setOnClickListener(new View.OnClickListener() {
				@Override public void onClick(View v) { showAddDialog(); }
			});
    }

    private void makeCall(String code) {
        if (checkSelfPermission(Manifest.permission.CALL_PHONE)!= PackageManager.PERMISSION_GRANTED) {
            pendingUSSD = code;
            requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL);
        } else {
            dialUSSD(code);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (pendingUSSD!= null) {
                    dialUSSD(pendingUSSD);
                    pendingUSSD = null;
                }
            } else {
                Toast.makeText(this, "Permiso denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showDialConfirm(final NumberModel item) {
        new AlertDialog.Builder(this)
			.setTitle("Confirmar")
			.setMessage("¿Marcar " + item.getCode() + "?")
			.setPositiveButton("Llamar", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) { makeCall(item.getCode()); }
            })
			.setNegativeButton("Cancelar", null).show();
    }

    private void dialUSSD(String code) {
        try {
            Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(code)));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Error al marcar", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteConfirm(final NumberModel item) {
        new AlertDialog.Builder(this)
			.setTitle("Borrar")
			.setMessage("¿Borrar " + item.getLabel() + "?")
			.setPositiveButton("Borrar", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    db.deleteNumber(item.getId());
                    loadData();
                }
            })
			.setNegativeButton("Cancelar", null).show();
    }

    private void showAddDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_number, null);
        final EditText etLabel = view.findViewById(R.id.etLabel);
        final EditText etCode = view.findViewById(R.id.etCode);
        final AlertDialog dialog = new AlertDialog.Builder(this)
			.setTitle("Agregar USSD")
			.setView(view)
			.setPositiveButton("Guardar", null)
			.setNegativeButton("Cancelar", null)
			.create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
				@Override public void onShow(DialogInterface d) {
					dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
							@Override public void onClick(View v) {
								String label = etLabel.getText().toString().trim();
								String code = etCode.getText().toString().trim();
								if (label.isEmpty() || code.isEmpty()) {
									Toast.makeText(MainActivity.this, "Completa ambos campos", Toast.LENGTH_SHORT).show();
									return;
								}
								if (!USSD_PATTERN.matcher(code).matches()) {
									Toast.makeText(MainActivity.this, "Formato inválido. Ej: *105#", Toast.LENGTH_SHORT).show();
									return;
								}
								db.addNumber(label, code);
								loadData();
								dialog.dismiss();
							}
						});
				}
			});
        dialog.show();
    }

    private void loadData() {
        numberList = db.getAllNumbers();
        if (adapter == null) {
            adapter = new NumberAdapter(this, numberList);
            gridView.setAdapter(adapter);
        } else {
            adapter.updateList(numberList);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}
