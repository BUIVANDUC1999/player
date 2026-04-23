package com.exam.player.controller;

import com.exam.player.entity.Indexer;
import com.exam.player.entity.Player;
import com.exam.player.entity.PlayerIndex;
import com.exam.player.repository.IndexerRepository;
import com.exam.player.repository.PlayerIndexRepository;
import com.exam.player.repository.PlayerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/players")
public class PlayerController {

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private IndexerRepository indexerRepository;

    @Autowired
    private PlayerIndexRepository playerIndexRepository;

    @GetMapping
    public String showPage(Model model) {
        model.addAttribute("indexers", indexerRepository.findAll());
        model.addAttribute("playerIndexes", playerIndexRepository.findAll());
        return "player-info";
    }

    @PostMapping("/add")
    public String addPlayer(@RequestParam(required = false) String playerName,
                            @RequestParam(required = false) String playerAge,
                            @RequestParam(required = false) Integer indexId,
                            @RequestParam(required = false) Float value,
                            RedirectAttributes redirectAttrs) {

        if (playerName == null || playerName.trim().isEmpty() ||
                playerAge == null || playerAge.trim().isEmpty() ||
                indexId == null || value == null) {
            redirectAttrs.addFlashAttribute("error", "Vui lòng nhập đầy đủ tất cả các trường thông tin!");
            return "redirect:/players";
        }

        Optional<Indexer> indexerOpt = indexerRepository.findById(indexId);
        if (indexerOpt.isEmpty()) {
            redirectAttrs.addFlashAttribute("error", "Lỗi: Không tìm thấy loại chỉ số này!");
            return "redirect:/players";
        }

        Indexer selectedIndex = indexerOpt.get();
        Float min = selectedIndex.getValueMin();
        Float max = selectedIndex.getValueMax();

        if (min == null || max == null) {
            redirectAttrs.addFlashAttribute("error", "Lỗi cấu hình Min/Max trong Database!");
            return "redirect:/players";
        }

        if (value < min || value > max) {
            redirectAttrs.addFlashAttribute("error", "Giá trị không hợp lệ! " + selectedIndex.getName() + " phải từ [" + min + " - " + max + "]");
            return "redirect:/players";
        }

        try {
            Player player = new Player();
            player.setName(playerName);
            player.setFull_name(playerName);
            player.setAge(playerAge);
            player.setIndexer(selectedIndex);
            player = playerRepository.save(player);

            PlayerIndex playerIndex = new PlayerIndex();
            playerIndex.setPlayer(player);
            playerIndex.setIndexer(selectedIndex);
            playerIndex.setValue(value);
            playerIndexRepository.save(playerIndex);

            redirectAttrs.addFlashAttribute("success", "Thêm thành công!");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }

        return "redirect:/players";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model) {
        Optional<PlayerIndex> piOpt = playerIndexRepository.findById(id);
        if (piOpt.isPresent()) {
            model.addAttribute("playerIndex", piOpt.get());
            model.addAttribute("indexers", indexerRepository.findAll());
            return "edit-player";
        }
        return "redirect:/players";
    }

    @PostMapping("/update")
    public String updatePlayer(@RequestParam Integer piId,
                               @RequestParam String playerName,
                               @RequestParam String playerAge,
                               @RequestParam Integer indexId,
                               @RequestParam Float value,
                               RedirectAttributes redirectAttrs) {

        Optional<PlayerIndex> piOpt = playerIndexRepository.findById(piId);
        if (piOpt.isPresent()) {
            PlayerIndex pi = piOpt.get();
            Indexer idx = indexerRepository.findById(indexId).orElse(null);

            if (idx != null) {
                if (idx.getValueMin() == null || idx.getValueMax() == null) {
                    redirectAttrs.addFlashAttribute("error", "Lỗi cấu hình DB!");
                    return "redirect:/players";
                }
                if (value < idx.getValueMin() || value > idx.getValueMax()) {
                    redirectAttrs.addFlashAttribute("error", "Giá trị nằm ngoài khoảng cho phép!");
                    return "redirect:/players";
                }
            }

            Player p = pi.getPlayer();
            p.setName(playerName);
            p.setAge(playerAge);
            playerRepository.save(p);

            pi.setIndexer(idx);
            pi.setValue(value);
            playerIndexRepository.save(pi);
            redirectAttrs.addFlashAttribute("success", "Cập nhật thành công!");
        }
        return "redirect:/players";
    }

    @GetMapping("/delete/{id}")
    public String deletePlayer(@PathVariable Integer id, RedirectAttributes redirectAttrs) {
        try {
            Optional<PlayerIndex> piOpt = playerIndexRepository.findById(id);
            if (piOpt.isPresent()) {
                PlayerIndex pi = piOpt.get();
                Player p = pi.getPlayer();
                playerIndexRepository.delete(pi);
                if (p != null) {
                    playerRepository.delete(p);
                }
                redirectAttrs.addFlashAttribute("success", "Đã xóa thành công!");
            }
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Lỗi xóa: " + e.getMessage());
        }
        return "redirect:/players";
    }
}